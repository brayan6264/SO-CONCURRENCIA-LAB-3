# Laboratorio de concurrencia con contenedores

Cinco contenedores worker (Java 21) consumen en paralelo una cola de 500 registros en PostgreSQL, guardan sus resultados en una tabla común y escriben en una bitácora compartida. El sistema tiene dos modos:

- **SAFE**: usa locks en cada recurso compartido por lo que no hay duplicados ni pérdidas.
- **UNSAFE**: quita los locks para reproducir condiciones de carrera y poder compararlas.

## Qué hace cada worker

1. Reclama un registro pendiente (`FOR UPDATE SKIP LOCKED`) y lo marca `in_process`.
2. Lo procesa: cuenta palabras y calcula un SHA-256 (con una demora aleatoria de 100 a 300 ms para que la concurrencia sea observable).
3. En una sola transacción inserta el resultado en `result`, marca el registro `processed` y actualiza el contador global.
4. Escribe cada evento en una bitácora compartida (`/shared/concurrent-journal.log`) y, al terminar, publica su resumen con escritura atómica.

Cada worker corre 3 hilos y abre como máximo 2 conexiones a la vez.

## Arquitectura

| Contenedor | Imagen | Función |
|---|---|---|
| `so-lab-db` | postgres:16-alpine | Base de datos compartida |
| `so-lab-db-init` | postgres:16-alpine | Ejecuta `db/init.sql` (tablas y 500 registros) y termina con código 0 |
| `so-lab-worker-1` a `5` | imagen propia (`worker/`) | Procesan la cola |

Tablas: `input` (la cola), `result` (resultados, `id SERIAL`) y `stats` (contador global).

El worker usa arquitectura hexagonal: `domain` (modelos y lógica, sin dependencias), `application` (casos de uso y puertos) e `infrastructure` (JDBC, archivos, consola, configuración). Solo `WorkerAssembler` conoce las clases concretas.

## Estructura del repositorio

```
docker-compose.yml        Base de datos, inicializador y 5 workers
db/init.sql               Creación de tablas y carga de datos (idempotente)
db/verify.sql             8 consultas de verificación
scripts/run-evidence.ps1  Despliegue completo y captura de evidencia
worker/                   Código del worker (Maven, Java 21) y Containerfile
evidence/safe/            Evidencia de la ejecución con locks
evidence/unsafe/          Evidencia de la ejecución sin locks
```

## Requisitos

- Podman 5 con su máquina iniciada (`podman machine start`).
- `podman-compose` (`pip install podman-compose`) con su carpeta de scripts en el `PATH`.
- Java 21 y Maven 3.9, solo para compilar o probar fuera del contenedor.

## Cómo ejecutarlo

Con evidencia (recomendado). Desde la raíz del proyecto, en PowerShell:

```powershell
.\scripts\run-evidence.ps1 -Mode SAFE
.\scripts\run-evidence.ps1 -Mode UNSAFE
```

El script borra el estado anterior, construye la imagen, inicializa la base, arranca los cinco workers a la vez, toma capturas y guarda todo en `evidence/safe` o `evidence/unsafe`.

Manualmente:

```powershell
podman compose down -v
podman compose up --build
Get-Content db\verify.sql -Raw | podman exec -i so-lab-db psql -U lab -d lab
```

Para elegir el modo en la ejecución manual, define `CONCURRENCY_MODE=UNSAFE` antes de `podman compose up` (por defecto es `SAFE`).

Pruebas unitarias:

```bash
cd worker
mvn test
```

## Resultados

| Medida | SAFE | UNSAFE |
|---|---|---|
| Registros en `processed` | 500 de 500 | 500 de 500 |
| Filas en `result` | 500 | 1582 |
| Registros procesados más de una vez | 0 | 1082 filas sobrantes |
| Registros sin resultado | 0 | 0 |
| Ids de `result` | 1 a 500, sin repetir | 1 a 1582, sin repetir |
| Contador global frente a filas | 500 y 500 | 1408 y 1582 (174 actualizaciones perdidas) |
| Reparto por worker | 93 a 105 | 312 a 322 |

Sin locks, la lectura de la cola produce duplicados y el contador pierde actualizaciones. Los ids autoincrementales siguen siendo únicos en ambos modos, porque los asigna PostgreSQL.

Nota: PostgreSQL guarda las marcas de tiempo en UTC, mientras que `podman ps` muestra la hora local (UTC−5).

## Archivos de evidencia

| Archivo | Contenido |
|---|---|
| `container-states.txt` | Salida de `podman ps` antes, durante y después de la ejecución |
| `db-locks-during-run.txt` | Sesiones y locks activos en PostgreSQL durante la ejecución |
| `so-lab-worker-N.log` | Log de cada worker con marcas de tiempo en microsegundos |
| `shared-volume.txt` | Resúmenes de cada worker y bitácora compartida |
| `verification.txt` | Resultado de las 8 consultas de `db/verify.sql` |
| `screenshots/` | Capturas de pantalla: contenedores en ejecución (SAFE y UNSAFE) y locks en PostgreSQL |
