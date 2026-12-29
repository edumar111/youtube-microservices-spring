-- Especial CDC — lo que Debezium necesita en shoppingdb. Se puede ejecutar las veces que haga falta.
\set ON_ERROR_STOP on
BEGIN;

-- 1. Usuarios con permisos mínimos: Debezium replica y lee la outbox; monitor solo ve estadísticas.
SELECT 'CREATE ROLE debezium' WHERE NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'debezium') \gexec
ALTER ROLE debezium WITH LOGIN REPLICATION PASSWORD :'debezium_password';
SELECT 'CREATE ROLE monitor' WHERE NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'monitor') \gexec
ALTER ROLE monitor WITH LOGIN PASSWORD :'monitor_password';
GRANT pg_monitor TO monitor;

-- 2. Paso del sondeo a CDC en bases que ya existían: se quitan los eventos ya enviados, para no
--    repetirlos, y los pendientes pasan a llamarse como su topic.
DO $$
BEGIN
    IF EXISTS (SELECT FROM information_schema.columns
               WHERE table_schema = 'public' AND table_name = 'outbox_event' AND column_name = 'sent') THEN
        DELETE FROM outbox_event WHERE sent;
        UPDATE outbox_event SET event_type = 'invoice-created' WHERE event_type = 'InvoiceCreated';
        ALTER TABLE outbox_event DROP COLUMN sent;
    END IF;
END $$;

-- 3. Latido: Debezium escribe aquí cada 10 s. Así confirma su avance aunque no haya facturas y
--    PostgreSQL puede liberar el WAL que generan las otras bases del servidor.
CREATE TABLE IF NOT EXISTS debezium_heartbeat (
    id        INT PRIMARY KEY,
    last_beat TIMESTAMPTZ NOT NULL
);

GRANT SELECT ON outbox_event TO debezium;
GRANT SELECT, INSERT, UPDATE ON debezium_heartbeat TO debezium;

-- 4. Publicación: qué tablas viajan por el WAL. Los borrados de la limpieza no se publican.
SELECT 'CREATE PUBLICATION shopping_outbox FOR TABLE outbox_event, debezium_heartbeat WITH (publish = ''insert, update'')'
WHERE NOT EXISTS (SELECT FROM pg_publication WHERE pubname = 'shopping_outbox') \gexec

COMMIT;
