# T2 · 5 — OpenTelemetry

## Objetivo

Seguir una petición a través de los tres servicios. Micrometer Tracing genera las trazas, OpenTelemetry las envía por OTLP
y Jaeger las muestra. `RestClient` propaga la cabecera `traceparent`, que es lo que une los tramos en una sola traza.

En Spring Boot 4 hace falta el módulo `spring-boot-micrometer-tracing-opentelemetry`: con solo el bridge y el exportador
no se envía nada.

## Probar

```bash
docker compose -f docker-compose.yml -f docker-compose.kong.yml -f docker-compose.observability.yml up --build -d
curl http://localhost:8000/invoices/1
open http://localhost:16686                        # Jaeger: servicio shopping-service
docker compose -f docker-compose.yml -f docker-compose.kong.yml -f docker-compose.observability.yml down -v
```

Resultado esperado: una traza de `GET /invoices/{id}` con tramos de `shopping-service`, `customer-service` y
`product-service`.
