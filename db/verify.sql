-- =====================================================================
-- Consultas de verificacion y evidencia de concurrencia.
-- =====================================================================
\pset footer off

\echo '1) Estado final de la tabla input (todo debe quedar processed)'
SELECT status, count(*) FROM input GROUP BY status ORDER BY status;

\echo '2) Reparto del trabajo entre contenedores'
SELECT worker_identifier, count(*) AS resultados,
       min(date) AS primera_insercion, max(date) AS ultima_insercion
FROM result GROUP BY worker_identifier ORDER BY worker_identifier;

\echo '3) Duplicados: input procesado mas de una vez (debe estar vacio en SAFE)'
SELECT input_id, count(*) AS veces, string_agg(worker_identifier, ',') AS workers
FROM result GROUP BY input_id HAVING count(*) > 1 ORDER BY input_id LIMIT 20;

\echo '4) Registros perdidos: input sin resultado (debe estar vacio)'
SELECT i.id FROM input i LEFT JOIN result r ON r.input_id = i.id
WHERE r.id IS NULL LIMIT 20;

\echo '5) Ids autoincrementales: unicos y contiguos'
SELECT count(*) AS filas, count(DISTINCT id) AS ids_unicos,
       min(id) AS id_min, max(id) AS id_max FROM result;

\echo '6) Contador global (advisory lock) vs filas reales: deben coincidir'
SELECT s.total_processed AS contador_global,
       (SELECT count(*) FROM result) AS filas_result,
       (SELECT count(*) FROM result) - s.total_processed AS actualizaciones_perdidas
FROM stats s;

\echo '7) Inserciones intercaladas: primeras 25 por orden de id'
SELECT id, input_id, worker_identifier, date FROM result ORDER BY id LIMIT 25;

\echo '8) Solapamiento temporal: ventana de actividad comun a los 5 workers'
SELECT max(inicio) AS todos_activos_desde, min(fin) AS todos_activos_hasta
FROM (SELECT min(date) inicio, max(date) fin FROM result GROUP BY worker_identifier) t;
