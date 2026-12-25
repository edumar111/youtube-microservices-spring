# T2 · 4 — Kong

## Objetivo

Poner una sola puerta de entrada delante de los servicios. Kong 3.9 funciona sin base de datos: las rutas, el límite de 60
peticiones por minuto y el identificador `X-Request-Id` están en `kong/kong.yml`.

## Probar

```bash
docker compose -f docker-compose.yml -f docker-compose.kong.yml up --build -d
curl -i http://localhost:8000/products
for i in $(seq 1 70); do curl -s -o /dev/null -w '%{http_code} ' http://localhost:8000/products; done
docker compose -f docker-compose.yml -f docker-compose.kong.yml down -v
```

Resultado esperado: la respuesta trae `X-Request-Id` y las cabeceras `RateLimit-*`. En el bucle, los `200` pasan a `429` al
superar las 60 peticiones de ese minuto.
