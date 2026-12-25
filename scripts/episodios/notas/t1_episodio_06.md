# T1 · 6 — Docker y Compose

## Objetivo

Empaquetar los tres servicios con Dockerfile multi-stage y levantarlos junto a PostgreSQL con un comando. Cada servicio
tiene su propia base de datos dentro del mismo PostgreSQL, y se activa con el perfil `postgres`.

La conexión queda con valores fijos en `application.yml`. Es a propósito: el episodio 8 lo corrige.

## Probar

```bash
docker compose up --build -d
docker compose ps
curl http://localhost:8091/products
curl http://localhost:8092/customers
curl http://localhost:8093/invoices/1
docker compose down -v
```

Resultado esperado: cuatro contenedores en marcha y las mismas respuestas que en local, ahora desde PostgreSQL.
