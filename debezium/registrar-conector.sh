#!/bin/bash
# Crea el conector o actualiza su configuración (PUT es idempotente) y espera a que esté en marcha.
set -euo pipefail
url="${CONNECT_URL:-http://connect:8083}/connectors/shopping-outbox"
curl -sS --fail-with-body -X PUT -H 'Content-Type: application/json' \
  --data @/debezium/shopping-outbox.json "$url/config" > /dev/null
for _ in $(seq 1 30); do
  estado=$(curl -s "$url/status")
  if [[ $estado == *'"tasks":[{'*'"state":"RUNNING"'* ]]; then echo "Conector en marcha"; exit 0; fi
  if [[ $estado == *'"state":"FAILED"'* ]]; then break; fi
  sleep 1
done
echo "El conector no arrancó: $estado" >&2
exit 1
