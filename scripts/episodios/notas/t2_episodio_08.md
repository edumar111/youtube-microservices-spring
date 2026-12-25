# T2 · 8 — Métricas y alertas

## Objetivo

Publicar las métricas de los tres servicios en `/actuator/prometheus`, leerlas con Prometheus, definir alertas y mostrarlas
en un dashboard de Grafana que se carga solo.

## Probar

```bash
docker compose -f docker-compose.yml -f docker-compose.kong.yml -f docker-compose.observability.yml up --build -d
open http://localhost:9090/targets                 # los 3 servicios en UP
open http://localhost:9090/alerts
open http://localhost:3000                         # Grafana: admin / admin
docker compose stop customer-service               # espera un poco más de un minuto y mira las alertas
docker compose -f docker-compose.yml -f docker-compose.kong.yml -f docker-compose.observability.yml down -v
```

Resultado esperado: los tres targets en `UP`. Al apagar Customer, la alerta `InstanceDown` se activa.
