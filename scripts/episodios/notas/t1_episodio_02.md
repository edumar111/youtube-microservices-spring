# T1 · 2 — Tu primer microservicio en 10 minutos

## Objetivo

Crear el proyecto Maven con un módulo, `product-service`, y responder `GET /products` con una lista en memoria.
Sin base de datos ni capas: lo justo para ver arrancar un microservicio con Spring Boot 4 y Java 25.

## Probar

```bash
./mvnw -pl product-service spring-boot:run
curl http://localhost:8091/products        # en otra terminal
```

Resultado esperado: un arreglo JSON con 3 productos; el primero es `adidas Cloudfoam Ultimate`.
