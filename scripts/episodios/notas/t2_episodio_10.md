# T2 · 10 — El cobro duplicado (PAY-017)

## Objetivo

Ver cómo un cliente acaba pagando dos veces cuando el proveedor cobra pero su respuesta se pierde, y evitarlo con una clave
de idempotencia, el estado `UNKNOWN` y una reconciliación periódica. Es una rama lateral que sale del episodio 9: la saga y
`shopping-service` no cambian.

- `payment-provider` simula el proveedor externo. Guarda los cobros en memoria y puede cobrar sin responder a tiempo.
- `payment-service` guarda el pago con su clave antes de cobrar y reintenta siempre con la misma clave.

## Probar

Primero, el error. Con la clave apagada:

```bash
APP_IDEMPOTENCY_ENABLED=false make up
TOKEN=$(make -s token | python3 -c 'import json,sys; print(json.load(sys.stdin)["access_token"])')

# Una factura nueva; la saga la confirma en un par de segundos
curl -s -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' localhost:8000/invoices \
  -d '{"numberInvoice":"P-1","customerId":1,"items":[{"productId":1,"quantity":1,"price":10}]}'
ID=100                                              # el id de la respuesta anterior

curl -X POST "localhost:8096/simulator/lose-responses?times=1"
curl -s -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  localhost:8000/payments -d "{\"invoiceId\":$ID}"
curl -s "localhost:8096/charges?reference=invoice-$ID"   # dos cobros para una sola factura
```

El pago sale `APPROVED` y nadie se entera del cobro de más. Ahora, con la clave:

```bash
make up                                             # vuelve a crear payment-service con la clave activa
```

Repite los pasos con otra factura: un solo cobro. Para ver `UNKNOWN`, pierde también los reintentos con `times=3`:

```bash
curl -s -H "Authorization: Bearer $TOKEN" localhost:8000/payments/<id-del-pago>
```

El pago responde `202` y `UNKNOWN`. Unos 30 segundos después, la reconciliación encuentra el cobro por su clave y pasa a
`APPROVED`, sin cobrar otra vez.

| Situación | Respuesta | Cobros |
| --- | --- | ---: |
| Se pierde una respuesta, sin clave | `200 APPROVED` | 2 |
| Se pierde una respuesta, con clave | `200 APPROVED` | 1 |
| Se pierden las tres respuestas | `202 UNKNOWN` y luego `APPROVED` | 1 |
| El proveedor está caído | `202 UNKNOWN` y luego `APPROVED` | 1 |
| Se paga dos veces la misma factura | El mismo pago | 1 |
| La factura no está `CONFIRMED` | `409` | 0 |

Los tests pasan de 14 a 23. `DuplicateChargeTest` reproduce el error y `PaymentIdempotencyTest` comprueba la solución.

Límite de la demo: los cobros del proveedor están en memoria y se pierden al reiniciarlo.
