# Especial — Outbox con CDC: del sondeo a Debezium

## Objetivo

Publicar los eventos de la outbox sin consultar la tabla cada segundo. Debezium lee el log de transacciones de PostgreSQL
(WAL) y los envía a Kafka; `OutboxRelay` y la columna `sent` desaparecen. La tabla outbox se queda, porque PostgreSQL y Kafka
no comparten transacción.

El capítulo lo deja preparado para producción: usuario con permisos mínimos, límite al WAL retenido, latido, métricas,
alertas, limpieza de la tabla y pasos de recuperación. Están en `docs/ESPECIAL-CDC-DEBEZIUM.md`, en la rama final.

## Probar

```bash
make up
curl -s localhost:8083/connectors/shopping-outbox/status        # connector y task en RUNNING
TOKEN=$(make -s token | sed 's/.*"access_token":"\([^"]*\)".*/\1/')
comprar() { curl -s -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{"numberInvoice":"0002","description":"compra","customerId":1,"items":[{"productId":1,"quantity":1,"price":178.89}]}' \
  http://localhost:8000/invoices; }

comprar; sleep 3
curl -s -H "Authorization: Bearer $TOKEN" http://localhost:8000/invoices     # CONFIRMED

docker compose -f docker-compose.all.yml kill connect                        # Debezium caído
comprar; sleep 3
curl -s -H "Authorization: Bearer $TOKEN" http://localhost:8000/invoices     # la nueva sigue en PENDING
docker compose -f docker-compose.all.yml start connect                       # al volver, pasa a CONFIRMED
make down
```

Resultado esperado: con Debezium caído la compra se acepta igual y espera en `PENDING`. Cuando Connect vuelve, la factura
termina en `CONFIRMED` sin hacer nada más. Si lo dejas apagado algo más de un minuto, Prometheus
(http://localhost:9090/alerts) muestra `ReplicationSlotInactive`. Los tests pasan de 17 a 19.
