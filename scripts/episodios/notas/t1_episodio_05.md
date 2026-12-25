# T1 · 5 — De uno a tres servicios: Customer y Shopping

## Objetivo

Añadir `customer-service` (clientes y regiones) y `shopping-service` (facturas) con la misma estructura hexagonal, cada
uno con su base de datos. Shopping guarda solo `customerId` y `productId`: todavía no pregunta nada a los otros
servicios.

## Probar

Cada servicio en su terminal:

```bash
./mvnw -pl product-service spring-boot:run
./mvnw -pl customer-service spring-boot:run
./mvnw -pl shopping-service spring-boot:run
```

```bash
curl http://localhost:8092/customers/1
curl http://localhost:8093/invoices/1
```

Resultado esperado: el cliente `Andrés Guzmán` y una factura con `"customerId":1` y tres ítems con `productId` 1, 2 y 3.
La factura no trae el nombre del cliente ni el de los productos.
