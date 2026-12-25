# T2 · 6 — Seguridad con OAuth2 y JWT

## Objetivo

Añadir `auth-server`, que emite tokens JWT con Spring Authorization Server. Los tres servicios los validan como resource
servers y Shopping reenvía el token cuando llama a Product y Customer.

## Probar

```bash
docker compose -f docker-compose.yml -f docker-compose.kong.yml -f docker-compose.observability.yml up --build -d
curl -i http://localhost:8000/products             # sin token

TOKEN=$(curl -s -u store-client:store-secret -d grant_type=client_credentials \
  http://localhost:9000/oauth2/token | sed 's/.*"access_token":"\([^"]*\)".*/\1/')
curl -H "Authorization: Bearer $TOKEN" http://localhost:8000/products
curl -H "Authorization: Bearer $TOKEN" http://localhost:8000/invoices/1
docker compose -f docker-compose.yml -f docker-compose.kong.yml -f docker-compose.observability.yml down -v
```

Resultado esperado: `401` sin token. Con token, los 3 productos y la factura con cliente y productos, lo que confirma que el
token se reenvía. Los tests quedan en 12.
