# T2 · 4 — Kong

- Rama base: `t2_episodio_04_base`
- Rama final: `t2_episodio_04_final`

## Objetivo

Poner una sola puerta de entrada delante de los servicios. Kong 3.9 funciona sin base de datos: las rutas, el límite de 60
peticiones por minuto y el identificador `X-Request-Id` están en `kong/kong.yml`.

> Los comentarios `Ep. N` del código usan la numeración original del curso, que no coincide con la de los videos.

## Cómo usar

```bash
git checkout t2_episodio_04_base                    # el proyecto al empezar el video
git diff t2_episodio_04_base..t2_episodio_04_final                # todo lo que cambia
git checkout t2_episodio_04_final                   # el proyecto al terminar
```

## Archivos

| Estado | Archivo | Añadidas | Quitadas |
| --- | --- | ---: | ---: |
| nuevo | `docker-compose.kong.yml` | 32 | 0 |
| nuevo | `kong/kong.yml` | 45 | 0 |

## Código nuevo

### `docker-compose.kong.yml`

````yaml
# Ep. 9 — Añade Kong (DB-less) al stack. Se usa como override del compose base:
#   docker compose -f docker-compose.yml -f docker-compose.kong.yml up -d
# Proxy en http://localhost:8000 (p.ej. GET http://localhost:8000/products),
# Admin API en http://localhost:8001.
services:
  kong:
    image: kong:3.9
    environment:
      KONG_DATABASE: "off"
      KONG_DECLARATIVE_CONFIG: /kong/kong.yml
      KONG_PROXY_ACCESS_LOG: /dev/stdout
      KONG_ADMIN_ACCESS_LOG: /dev/stdout
      KONG_PROXY_ERROR_LOG: /dev/stderr
      KONG_ADMIN_ERROR_LOG: /dev/stderr
      KONG_ADMIN_LISTEN: 0.0.0.0:8001
    volumes:
      - ./kong/kong.yml:/kong/kong.yml:ro
    ports:
      - "8000:8000"   # proxy
      - "8001:8001"   # admin API
    depends_on:
      product-service:
        condition: service_started
      customer-service:
        condition: service_started
      shopping-service:
        condition: service_started
    healthcheck:
      test: ["CMD", "kong", "health"]
      interval: 10s
      timeout: 5s
      retries: 5
````

### `kong/kong.yml`

````yaml
# Ep. 9 — Kong API Gateway en modo DB-less (declarativo).
# Puerta de entrada única: enruta a los microservicios por su DNS de Docker.
_format_version: "3.0"
_transform: true

services:
  - name: product-service
    url: http://product-service:8091
    routes:
      - name: products
        paths:
          - /products
        strip_path: false

  - name: customer-service
    url: http://customer-service:8092
    routes:
      - name: customers
        paths:
          - /customers
        strip_path: false
      - name: regions
        paths:
          - /regions
        strip_path: false

  - name: shopping-service
    url: http://shopping-service:8093
    routes:
      - name: invoices
        paths:
          - /invoices
        strip_path: false

# Rate limiting global (política local, en memoria de cada nodo Kong).
plugins:
  - name: rate-limiting
    config:
      minute: 60
      policy: local
  - name: correlation-id
    config:
      header_name: X-Request-Id
      generator: uuid
      echo_downstream: true
````

## Probar

```bash
docker compose -f docker-compose.yml -f docker-compose.kong.yml up --build -d
curl -i http://localhost:8000/products
for i in $(seq 1 70); do curl -s -o /dev/null -w '%{http_code} ' http://localhost:8000/products; done
docker compose -f docker-compose.yml -f docker-compose.kong.yml down -v
```

Resultado esperado: la respuesta trae `X-Request-Id` y las cabeceras `RateLimit-*`. En el bucle, los `200` pasan a `429` al
superar las 60 peticiones de ese minuto.
