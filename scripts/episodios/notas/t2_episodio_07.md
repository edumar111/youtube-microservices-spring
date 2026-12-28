# T2 · 7 — Kafka, Saga y Outbox

## Objetivo

Resolver la inconsistencia de la temporada. La factura nace en `PENDING` y su evento se guarda en `outbox_event` dentro de
la misma transacción. Un proceso lo publica en Kafka, Product descuenta el stock y responde, y Shopping confirma o cancela
la factura. El descuento síncrono por HTTP desaparece.

Kafka puede entregar un evento más de una vez. Cada uno lleva un `eventId` y Product guarda los que ya procesó en
`processed_event`, así que un evento repetido no descuenta stock dos veces.

## Probar

```bash
docker compose -f docker-compose.yml -f docker-compose.kong.yml -f docker-compose.observability.yml up --build -d
TOKEN=$(curl -s -u store-client:store-secret -d grant_type=client_credentials \
  http://localhost:9000/oauth2/token | sed 's/.*"access_token":"\([^"]*\)".*/\1/')
curl -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{"numberInvoice":"0002","description":"compra","customerId":1,"items":[{"productId":1,"quantity":1,"price":178.89}]}' \
  http://localhost:8000/invoices
sleep 3
curl -H "Authorization: Bearer $TOKEN" http://localhost:8000/invoices
docker compose -f docker-compose.yml -f docker-compose.kong.yml -f docker-compose.observability.yml down -v
```

Resultado esperado: la factura responde `PENDING` y a los pocos segundos aparece `CONFIRMED`. Si repites la compra con
`"quantity":99999`, termina en `CANCELLED`. Los tests quedan en 15.
