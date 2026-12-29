#!/bin/sh
# Espera a que shopping-service cree su tabla outbox y prepara la base para Debezium.
set -eu
until [ "$(psql -tAc "SELECT to_regclass('public.outbox_event') IS NOT NULL")" = "t" ]; do
  echo "Esperando a que shopping-service cree outbox_event..."
  sleep 2
done
psql -v debezium_password="$DEBEZIUM_DB_PASSWORD" -v monitor_password="$MONITOR_DB_PASSWORD" -f /debezium/preparar-bd.sql
