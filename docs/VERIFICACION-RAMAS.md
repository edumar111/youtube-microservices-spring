# Verificación de las ramas por episodio

Hecha el 25 de diciembre de 2026 con GraalVM 25.0.5.1 y Docker 29.8.2, en macOS (arm64).

- **Tests:** `./mvnw clean verify` en cada rama final.
- **Humo:** el sistema del episodio levantado de verdad, con las comprobaciones de la tabla. Desde T2 · 6, el puerto 9000 del
  `auth-server` se publicó en el 19000 porque el 9000 estaba ocupado.
- **Commit:** el de código con el que se hizo la verificación. Encima de él van los de `AYUDA_EPISODIO.md` y, desde
  T2 · 6, el arreglo del healthcheck descrito al final.

| Rama final | Commit | Tests | Humo | Resultado |
| --- | --- | ---: | --- | --- |
| `t1_episodio_02_final` | `0566ab3` | 0 | JAR local: `GET /products` devuelve 3 productos | Pasa |
| `t1_episodio_04_final` | `fba73e5` | 0 | JAR local: 200, 404, 409, 400 y consola H2 | Pasa |
| `t1_episodio_05_final` | `7067dab` | 0 | JAR local: cliente y factura solo con identificadores | Pasa |
| `t1_episodio_06_final` | `39a5ce8` | 0 | Compose: tres servicios sobre PostgreSQL | Pasa |
| `t1_episodio_07_final` | `1264d6f` | 7 | Compose: igual que T1 · 6 | Pasa |
| `t1_episodio_08_final` | `c991ee5` | 7 | Compose: igual, con variables de entorno | Pasa |
| `t1_episodio_09_final` | `d4bd2a3` | 7 | Compose y carga: 1.000 peticiones en 5,1 s sin virtual threads y 1,6 s con ellos | Pasa |
| `t1_episodio_10_final` | `66f09a1` | 7 | Binario nativo de Product: 200, 201, 400 y 404 como el JAR; arranca en 0,11 s frente a 1,79 s | Pasa |
| `t2_episodio_01_final` | `abee869` | 8 | Factura enriquecida, stock descontado; con Product apagado, 500 y factura guardada | Pasa |
| `t2_episodio_02_final` | `1dea910` | 10 | Con Product apagado, fallback y 201; con Customer apagado, 500 | Pasa |
| `t2_episodio_03_final` | `ef42b84` | 9 | Circuito `OPEN` y fallback en los dos clientes | Pasa |
| `t2_episodio_04_final` | `ff46fc6` | 9 | Por Kong: `X-Request-Id` y 429 al pasar el límite | Pasa |
| `t2_episodio_05_final` | `3b56ac2` | 9 | Una traza en Jaeger con los tres servicios | Pasa |
| `t2_episodio_06_final` | `668cdc0` | 12 | 401 sin token; con token, factura enriquecida | Pasa |
| `t2_episodio_07_final` | `07165a9` | 12 | Factura `CONFIRMED` con stock y `CANCELLED` sin él | Pasa |
| `t2_episodio_08_final` | `dc3f4a3` | 12 | Prometheus lee 3 de 3 servicios y Grafana responde | Pasa |
| `t2_episodio_09_final` | `ac7ce0e` | 14 | 593 productos sin token, login propio y CORS | Pasa |
| `t2_episodio_10_final` | `24866cd` | 23 | Respuesta perdida: 2 cobros sin clave y 1 con ella; `UNKNOWN` reconciliado a `APPROVED` | Pasa |
| `especial_ia_final` | `e88d159` | 17 | Chat por Kong con el LLM desactivado; con `claude-haiku-4-5`, 4 respuestas iguales al catálogo | Pasa |

Las ramas de T1 · 2, 4, 5 y 6 compilan, pero todavía no tienen tests: llegan en T1 · 7.

**Invariante:** sin `AYUDA_EPISODIO.md`, el código de `especial_ia_final` es idéntico al de `main`. Solo difieren `README.md`, `docs/` y `scripts/episodios/`,
que documentan las ramas (`git diff --stat main especial_ia_final`).

## Arreglo posterior: healthcheck del `auth-server`

El healthcheck usaba `wget`, que no viene en la imagen JRE, y el contenedor quedaba siempre `unhealthy`. Ahora usa `bash`.
Se comprobó en cada rama final levantando solo `auth-server` con `docker compose up --build --wait`, con el puerto publicado
en el 19000. No se repitieron los tests ni el humo completo, porque solo cambia `docker-compose.yml`.

| Rama final | Commit del arreglo | Estado de `auth-server` |
| --- | --- | --- |
| `t2_episodio_06_final` | `8368317` | `healthy` |
| `t2_episodio_07_final` | `fe66c8e` | `healthy` |
| `t2_episodio_08_final` | `0cd7d18` | `healthy` |
| `t2_episodio_09_final` | `b4b9cee` | `healthy` |
| `t2_episodio_10_final` | `bcf42bd` | `healthy` |
| `especial_ia_final` | `3301687` | `healthy` |

## Arreglo posterior: descuento de stock en una sola transacción

Hecho el 28 de diciembre de 2026. Si fallaba un ítem de la factura, el stock de los anteriores ya se había descontado y no
se devolvía. Ahora se descuentan todos los ítems o ninguno, y `ProductSagaKafkaTest` lo comprueba. El arreglo está también
en las ramas base de T2 · 8, 9, 10 y del Especial, que tienen el mismo código que la final anterior. Se repitió
`./mvnw clean verify` en cada rama final, pero no el humo con Compose.

| Rama final | Commit del arreglo | Tests | Resultado |
| --- | --- | ---: | --- |
| `t2_episodio_07_final` | `362c465` | 13 | Pasa |
| `t2_episodio_08_final` | `8fcf85f` | 13 | Pasa |
| `t2_episodio_09_final` | `abf31b9` | 15 | Pasa |
| `t2_episodio_10_final` | `f7f4ae7` | 24 | Pasa |
| `especial_ia_final` | `9a71485` | 18 | Pasa |

## Arreglo posterior: eventos de Kafka repetidos

Hecho el 28 de diciembre de 2026. Si Kafka entregaba dos veces el mismo `invoice-created`, el stock se descontaba dos veces.
Ahora cada evento lleva un `eventId` y `product-service` guarda los ya procesados en `processed_event`. Está en las mismas
ramas que el arreglo anterior.

En cada rama final se repitieron `./mvnw clean verify` y el humo con Compose, por Kong: factura `CONFIRMED` con su stock
descontado, el mismo evento reenviado a Kafka sin un segundo descuento, y factura `CANCELLED` sin descontar ningún ítem
cuando falta stock del segundo. Este humo cubre también el arreglo anterior.

| Rama final | Commit del arreglo | Tests | Resultado |
| --- | --- | ---: | --- |
| `t2_episodio_07_final` | `3737cec` | 15 | Pasa |
| `t2_episodio_08_final` | `c70534b` | 15 | Pasa |
| `t2_episodio_09_final` | `d055b30` | 17 | Pasa |
| `t2_episodio_10_final` | `fdc1ad7` | 26 | Pasa |
| `especial_ia_final` | `0ee1f90` | 20 | Pasa |

## Especial: outbox con Debezium

Hecho el 28 de diciembre de 2026. `especial_cdc_final` sale de T2 · 9 y es lateral: su código no está en `main`. El código se
verificó en el commit `f90f45a`: pasan los 19 tests y el sistema completo se probó con Compose, por Kong.

| Prueba | Resultado |
| --- | --- |
| Factura con stock y factura sin stock en el segundo ítem | `CONFIRMED` y `CANCELLED`, sin descuentos parciales |
| Compra con Kafka Connect caído | Se acepta en `PENDING` y pasa a `CONFIRMED` al volver Connect |
| Slot perdido y recreado | Se republican los 4 eventos y el stock no se descuenta dos veces |
| Reinicio de `shopping-service` y apagado completo sin borrar volúmenes | Las facturas se conservan y las nuevas se confirman |
| Base que venía del sondeo | Se quita `sent`, se borran los eventos enviados y se conservan los pendientes |
| Alertas con Connect caído | Saltan `InstanceDown` y `ReplicationSlotInactive` |

No se probaron varios nodos de Kafka o Connect, el límite de 1 GB de WAL ni las alertas `ReplicationSlotWalHigh` y
`DebeziumConnectorDown`.

## Arreglo posterior: las facturas sobreviven a los reinicios

Hecho el 28 de diciembre de 2026. `data.sql` de `shopping-service` borraba todas las facturas en cada arranque y volvía a
numerarlas desde 100. Ahora la factura de ejemplo se inserta una sola vez. El arreglo está en todas las ramas desde
`t1_episodio_05_final`, bases incluidas, así que no aparece como cambio de ningún episodio posterior.

- **Tests:** solo los de `shopping-service`, el único módulo que cambia, en las 16 ramas finales desde T1 · 7. Todos pasan.
- **Reinicio real:** el servicio arrancado dos veces sobre la misma base PostgreSQL, en `t1_episodio_06_final`
  (`8c71d8d`) y `especial_ia_final` (`d1eb48b`): las facturas creadas se conservan y la numeración sigue.
- **H2:** `t1_episodio_05_final` (`533177d`) arranca con la factura de ejemplo y crea la 100. Ahí la base está en
  memoria, así que se vacía al apagar.

## Arreglo posterior: productos, stock y clientes sobreviven a los reinicios

Hecho el 29 de diciembre de 2026. `product-service` y `customer-service` también vaciaban sus tablas en cada arranque. Ahora los
datos de ejemplo se insertan solo con las tablas vacías y el catálogo de Docker se carga una sola vez. El arreglo está en todas
las ramas desde `t1_episodio_04_final`, bases incluidas.

- **Tests:** los de `product-service` y `customer-service` en las 16 ramas finales desde T1 · 7. Todos pasan.
- **Reinicio real:** los dos servicios arrancados varias veces sobre la misma base PostgreSQL, en `t1_episodio_06_final` y
  `especial_ia_final`: se conservan los productos y clientes nuevos, el stock y la numeración.
- **Catálogo de Docker:** en `especial_ia_final`, con el perfil `postgres,docker`: reemplaza la semilla demo por los 593
  productos y, tras dos reinicios, conserva los productos nuevos y el stock descontado. No se repitió con Docker Compose.
- **H2:** `t1_episodio_04_final` y `t1_episodio_05_final` arrancan con los datos de ejemplo.

## Arreglo posterior: Kafka conserva los mensajes y retoma antes las compras

Hecho el 29 de diciembre de 2026, en `main` y en las ramas con Kafka, desde `t2_episodio_07_final`. Kafka guarda sus datos en el
volumen `kafkadata`, como ya hacía `especial_cdc_final`, y los consumidores usan `session.timeout.ms: 10000` en lugar de 45 s.

- **Tests:** los de `product-service` y `shopping-service` en las 6 ramas finales con Kafka. Todos pasan.
- **Docker Compose completo, con el código de `main`:** si Kafka cae antes que `shopping-service`, la siguiente factura se confirma
  a los 12 s (antes, 43 s). Una factura en `PENDING`, con el evento ya enviado a Kafka, se confirma después de `down` y `up`.
- **Reinicios con Docker Compose:** productos, stock, clientes y facturas quedan idénticos tras reiniciar los tres servicios,
  reiniciar todos los contenedores y hacer `down` y `up`. Con `down -v` vuelve el catálogo original.

En las demás ramas solo se validó la configuración de Compose.

## Arreglo posterior: la sesión de la tienda dura 1 hora

Hecho el 29 de diciembre de 2026, en `main`, en las ramas desde `t2_episodio_09_final` y en `16-frontend`, las únicas con el cliente
`store-spa`. El token duraba 5 minutos y, sin refresh token, la sesión se cerraba en mitad de una compra.

- **Compilación:** `auth-server` en las 4 ramas finales y en `16-frontend`. Este módulo no tiene tests.
- **Login real, con el código de `main`:** el token de `store-spa` dura 1 hora y el de `store-client` sigue en 5 minutos.
