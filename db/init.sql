-- =====================================================================
-- Laboratorio de concurrencia con contenedores - Sistemas Operativos
-- Creacion de tablas e insercion de datos iniciales.
-- Lo ejecuta el contenedor "db-init" antes de que arranquen los workers.
-- Es idempotente y NO destructivo: puede re-ejecutarse con los workers
-- activos sin borrar nada. Para partir de cero: podman compose down -v
-- =====================================================================

-- Cola de trabajo: lotes de datos que los workers deben reclamar.
CREATE TABLE IF NOT EXISTS input (
    id                SERIAL PRIMARY KEY,
    description       TEXT        NOT NULL,
    status            VARCHAR(20) NOT NULL DEFAULT 'pending'
                      CHECK (status IN ('pending', 'in_process', 'processed')),
    worker_identifier VARCHAR(50)            -- trazabilidad: quien lo reclamo
);

-- Indice parcial: acelera la busqueda del siguiente registro pendiente.
CREATE INDEX IF NOT EXISTS idx_input_pending ON input (id) WHERE status = 'pending';

-- Tabla compartida de resultados. El id lo genera SIEMPRE la BD (SERIAL),
-- nunca la aplicacion: asi se evita la carrera de "leer el maximo y sumar 1".
CREATE TABLE IF NOT EXISTS result (
    id                SERIAL PRIMARY KEY,
    input_id          INT         REFERENCES input (id),
    worker_identifier VARCHAR(50) NOT NULL,
    result            TEXT        NOT NULL,
    date              TIMESTAMP   DEFAULT clock_timestamp()
);

-- Contador global: recurso compartido con lectura-modificacion-escritura,
-- protegido en la aplicacion con pg_advisory_xact_lock.
CREATE TABLE IF NOT EXISTS stats (
    id              INT PRIMARY KEY CHECK (id = 1),
    total_processed BIGINT NOT NULL DEFAULT 0
);
INSERT INTO stats (id, total_processed) VALUES (1, 0) ON CONFLICT (id) DO NOTHING;

-- Datos de prueba: 500 lotes con descripciones de longitud variable.
-- Solo se siembran si la tabla esta vacia (re-ejecucion segura).
INSERT INTO input (description)
SELECT format('Lote %s: %s', n, repeat('dato ', 1 + n % 7))
FROM generate_series(1, 500) AS n
WHERE NOT EXISTS (SELECT 1 FROM input);

SELECT status, count(*) FROM input GROUP BY status ORDER BY status;
