# T1 · 4 — Arquitectura hexagonal

## Objetivo

Convertir `product-service` en un servicio hexagonal. El dominio define puertos y casos de uso; la web y la base de
datos son adaptadores que se conectan a ellos. Los datos pasan de la memoria a H2 y los errores se responden con
`ProblemDetail`.

`Product` y `ProductController` del episodio 2 se eliminan: sus versiones nuevas viven en `domain/model` y en
`infrastructure/adapter/in/web`.

## Probar

```bash
./mvnw -pl product-service spring-boot:run
curl http://localhost:8091/products/1
curl -i http://localhost:8091/products/999
curl -i "http://localhost:8091/products/1/stock?quantity=999"
```

Resultado esperado:

- El producto 1, con su categoría `shoes` y 5 unidades de stock.
- `404` con `"detail":"Product not found: 999"`.
- `409` con `"detail":"Insufficient stock for product 1: have 5.0, requested 999.0"`.

La consola de H2 está en http://localhost:8091/h2-console (JDBC URL `jdbc:h2:mem:productdb`, usuario `sa`, sin contraseña).
