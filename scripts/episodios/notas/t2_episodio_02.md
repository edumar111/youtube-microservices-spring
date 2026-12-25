# T2 · 2 — Retry

## Objetivo

Reintentar las llamadas que fallan, con dos herramientas para comparar:

- **Resilience4j** en `ProductClientAdapter`: `@Retry` con `fallbackMethod`.
- **Spring 7** en `CustomerClientAdapter`: `@Retryable`, sin dependencias nuevas y sin fallback.

Las dos hacen 3 intentos. La diferencia está en qué pasa cuando se agotan.

## Probar

```bash
docker compose up --build -d
docker compose stop product-service
curl http://localhost:8093/invoices/1              # productos "unavailable"
curl -i -H 'Content-Type: application/json' \
  -d '{"numberInvoice":"0002","description":"compra","customerId":1,"items":[{"productId":1,"quantity":1,"price":178.89}]}' \
  http://localhost:8093/invoices
docker compose logs shopping-service | grep Fallback

docker compose start product-service && docker compose stop customer-service
curl -i http://localhost:8093/invoices/1
docker compose down -v
```

Resultado esperado: sin Product, la factura se lee con productos `unavailable` y crear responde `201` aunque el stock no se
descuente: el fallback oculta el error, no lo resuelve. Sin Customer responde `500`, porque el retry nativo no tiene
fallback. Los tests quedan en 10.

Espera 30 segundos después de apagar cada servicio. Sin timeouts, la primera llamada puede quedarse esperando más de un minuto.
