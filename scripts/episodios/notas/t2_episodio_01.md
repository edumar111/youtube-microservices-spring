# T2 · 1 — Adiós Feign, adiós Eureka

## Objetivo

Conectar Shopping con Product y Customer usando `RestClient` y HTTP Interfaces de Spring 7, y encontrarlos por el DNS de
Docker. La factura se enriquece con el cliente y los productos, y al crearla se descuenta el stock por HTTP.

La inconsistencia queda a la vista: primero se guarda la factura y después se descuenta el stock. Si Product no responde,
la factura ya existe y el stock no se movió.

También se retira la demo de virtual threads del episodio anterior.

## Probar

```bash
docker compose up --build -d
curl http://localhost:8093/invoices/1              # con cliente y productos
curl -i -H 'Content-Type: application/json' \
  -d '{"numberInvoice":"0002","description":"compra","customerId":1,"items":[{"productId":1,"quantity":1,"price":178.89}]}' \
  http://localhost:8093/invoices
curl http://localhost:8091/products/1              # el stock baja de 5 a 4

docker compose stop product-service
curl -i -H 'Content-Type: application/json' \
  -d '{"numberInvoice":"0002","description":"compra","customerId":1,"items":[{"productId":1,"quantity":1,"price":178.89}]}' \
  http://localhost:8093/invoices
curl http://localhost:8093/invoices                # la factura quedó guardada
docker compose down -v
```

Resultado esperado: la primera factura responde `201`. Con Product apagado responde `500`, pero la factura aparece en la
lista. Los tests quedan en 8.

Si haces la compra justo después de apagar Product, la respuesta puede tardar más de un minuto: Java recuerda unos segundos la
dirección del contenedor apagado y todavía no hay timeouts. Espera 30 segundos y el error llega al instante. El episodio 3
lo corrige.
