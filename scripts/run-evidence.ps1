<#
.SYNOPSIS
  Despliega el laboratorio desde cero y recolecta evidencia de concurrencia.
.PARAMETER Mode
  SAFE   = con locks (SKIP LOCKED, advisory lock, flock, mutex, semaforo).
  UNSAFE = sin locks, para reproducir condiciones de carrera.
.EXAMPLE
  .\scripts\run-evidence.ps1 -Mode SAFE
#>
param([ValidateSet('SAFE', 'UNSAFE')][string]$Mode = 'SAFE')

$ErrorActionPreference = 'Continue'  # podman escribe progreso en stderr
$Root = Split-Path -Parent $PSScriptRoot
$Out = Join-Path $Root "evidence\$($Mode.ToLower())"
$Workers = 1..5 | ForEach-Object { "so-lab-worker-$_" }
$Services = 1..5 | ForEach-Object { "worker-$_" }
$env:CONCURRENCY_MODE = $Mode

function Invoke-Psql([string]$Sql) {
    $Sql | podman exec -i so-lab-db psql -U lab -d lab
}

function Save-ContainerStates([string]$Label) {
    $states = podman ps -a --filter 'name=so-lab' `
        --format 'table {{.Names}}\t{{.Status}}\t{{.CreatedAt}}'
    $stamp = Get-Date -Format 'HH:mm:ss.fff'
    "### $Label ($stamp)", $states, '' | Add-Content (Join-Path $Out 'container-states.txt')
}

function Save-LockSnapshot([string]$Label) {
    $sql = @"
\echo '### $Label'
SELECT pid, application_name, state, wait_event_type, left(query, 70) AS query
FROM pg_stat_activity WHERE datname = 'lab' AND pid <> pg_backend_pid();
SELECT l.locktype, l.mode, l.granted, l.pid, l.objid AS advisory_key, c.relname
FROM pg_locks l LEFT JOIN pg_class c ON c.oid = l.relation
WHERE l.pid <> pg_backend_pid() AND (l.locktype IN ('advisory', 'tuple', 'transactionid')
   OR c.relname IN ('input', 'result', 'stats'));
"@
    Invoke-Psql $sql | Add-Content (Join-Path $Out 'db-locks-during-run.txt')
}

Push-Location $Root
try {
    Remove-Item $Out -Recurse -Force -ErrorAction SilentlyContinue
    New-Item -ItemType Directory -Force $Out | Out-Null

    Write-Host "== [$Mode] Reinicio limpio y construccion de la imagen"
    podman compose down -v *> $null
    podman compose build *> (Join-Path $Out 'build.log')

    Write-Host '== Base de datos + contenedor inicializador'
    podman compose up -d db db-init *> $null
    podman wait so-lab-db-init | Out-Null
    podman logs so-lab-db-init *> (Join-Path $Out 'db-init.log')

    Write-Host '== Creando los 5 workers y arrancandolos a la vez'
    podman compose up -d --no-start --no-deps @Services *> $null
    Save-ContainerStates 'Workers creados, aun detenidos'
    podman start @Workers | Out-Null

    foreach ($i in 1..3) {
        Start-Sleep -Seconds 2
        Save-ContainerStates "Ejecucion concurrente, captura $i"
        Save-LockSnapshot "Locks y sesiones activas, captura $i"
    }

    Write-Host '== Esperando a que todos los workers terminen'
    $codes = podman wait @Workers
    Save-ContainerStates "Workers finalizados (codigos de salida: $($codes -join ','))"

    Write-Host '== Recolectando logs, archivos compartidos y verificacion'
    foreach ($w in $Workers) { podman logs $w *> (Join-Path $Out "$w.log") }
    podman run --rm -v so-lab_shared-data:/shared:ro docker.io/library/postgres:16-alpine `
        sh -c 'cat /shared/summary-*.txt; echo; cat /shared/concurrent-journal.log' `
        *> (Join-Path $Out 'shared-volume.txt')
    Get-Content (Join-Path $Root 'db\verify.sql') -Raw | podman exec -i so-lab-db `
        psql -U lab -d lab *> (Join-Path $Out 'verification.txt')

    Get-Content (Join-Path $Out 'verification.txt') | Select-Object -First 40
    Write-Host "== Evidencia guardada en $Out"
}
finally {
    Pop-Location
}
