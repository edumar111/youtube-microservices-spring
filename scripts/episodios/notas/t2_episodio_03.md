# T2 · 3 — Resilience4j

## Objetivo

Completar la protección de Shopping: circuit breaker para dejar de llamar a un servicio caído, timeouts de 2 segundos en
`RestClient` y el estado de los circuitos en Actuator. Customer deja el retry nativo y pasa a Resilience4j para tener
fallback y circuit breaker.

## Probar

```bash
docker compose up --build -d
docker compose stop product-service
curl http://localhost:8093/invoices/1              # repítelo dos o tres veces
curl http://localhost:8093/actuator/circuitbreakers
docker compose start product-service               # espera 10 segundos y repite
docker compose down -v
```

Resultado esperado: la factura responde con productos `unavailable` y `productClient` pasa a `OPEN`. Con Product de vuelta,
las siguientes llamadas lo llevan a `HALF_OPEN` y después a `CLOSED`. Los tests quedan en 9.
