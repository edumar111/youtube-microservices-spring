# T2 · 9 — Todo el sistema con un comando

## Objetivo

Reunir todo en `docker-compose.all.yml` y un `Makefile`, y preparar el backend para la tienda en Angular: cliente PKCE
`store-spa`, CORS en Kong y en `auth-server`, catálogo público, página de login propia y catálogo de 593 productos con
imagen.

## Probar

```bash
make up
make ps
curl http://localhost:8000/products                # sin token: el catálogo es público
make token
open http://localhost:9000/login                   # user / password
make down
```

Resultado esperado: 593 productos sin iniciar sesión. Las facturas y los clientes siguen respondiendo `401` sin token. Los
tests quedan en 14.
