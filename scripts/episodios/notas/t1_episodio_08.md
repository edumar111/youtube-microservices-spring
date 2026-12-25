# T1 · 8 — Configuración sin dolor

## Objetivo

Sacar la configuración del código. La conexión a PostgreSQL pasa a variables de entorno con valores por defecto, y H2 se
separa en el perfil `local`, que queda activo si no se indica otro. La misma imagen sirve para cualquier entorno.

## Probar

```bash
./mvnw -pl product-service spring-boot:run         # perfil local, con H2
```

```bash
docker compose up --build -d                       # perfil postgres, con variables de entorno
docker compose exec product-service env | grep SPRING_
curl http://localhost:8091/products
docker compose down -v
```

Resultado esperado: el arranque local muestra `The following 1 profile is active: "local"`; en Docker se ven las variables
`SPRING_DATASOURCE_*` y el servicio responde los mismos 3 productos.
