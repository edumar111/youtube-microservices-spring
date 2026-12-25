# Verificación de las ramas por episodio

Hecha el 25 de diciembre de 2026 con GraalVM 25.0.5.1 y Docker 29.8.2, en macOS (arm64).

- **Tests:** `./mvnw clean verify` en cada rama final.
- **Humo:** el sistema del episodio levantado de verdad, con las comprobaciones de la tabla. Desde T2 · 6, el puerto 9000 del
  `auth-server` se publicó en el 19000 porque el 9000 estaba ocupado.
- **Commit:** el de código con el que se hizo la verificación. Encima de él van los de `AYUDA_EPISODIO.md` y, desde
  T2 · 6, el arreglo del healthcheck descrito al final.

| Rama final | Commit | Tests | Humo | Resultado |
| --- | --- | ---: | --- | --- |
| `t1_episodio_02_final` | `a6cfb94` | 0 | JAR local: `GET /products` devuelve 3 productos | Pasa |
| `t1_episodio_04_final` | `a087236` | 0 | JAR local: 200, 404, 409, 400 y consola H2 | Pasa |
| `t1_episodio_05_final` | `d7f4c7e` | 0 | JAR local: cliente y factura solo con identificadores | Pasa |
| `t1_episodio_06_final` | `dfcd69e` | 0 | Compose: tres servicios sobre PostgreSQL | Pasa |
| `t1_episodio_07_final` | `06ba789` | 7 | Compose: igual que T1 · 6 | Pasa |
| `t1_episodio_08_final` | `66f753d` | 7 | Compose: igual, con variables de entorno | Pasa |
| `t1_episodio_09_final` | `5c6618b` | 7 | Compose y carga: 1.000 peticiones en 5,1 s sin virtual threads y 1,6 s con ellos | Pasa |
| `t1_episodio_10_final` | `74d2edb` | 7 | Binario nativo de Product: 200, 201, 400 y 404 como el JAR; arranca en 0,11 s frente a 1,79 s | Pasa |
| `t2_episodio_01_final` | `92cf3c8` | 8 | Factura enriquecida, stock descontado; con Product apagado, 500 y factura guardada | Pasa |
| `t2_episodio_02_final` | `fd2bad4` | 10 | Con Product apagado, fallback y 201; con Customer apagado, 500 | Pasa |
| `t2_episodio_03_final` | `8cd8875` | 9 | Circuito `OPEN` y fallback en los dos clientes | Pasa |
| `t2_episodio_04_final` | `c142038` | 9 | Por Kong: `X-Request-Id` y 429 al pasar el límite | Pasa |
| `t2_episodio_05_final` | `084fafc` | 9 | Una traza en Jaeger con los tres servicios | Pasa |
| `t2_episodio_06_final` | `565f2a8` | 12 | 401 sin token; con token, factura enriquecida | Pasa |
| `t2_episodio_07_final` | `be2d401` | 12 | Factura `CONFIRMED` con stock y `CANCELLED` sin él | Pasa |
| `t2_episodio_08_final` | `658f2c2` | 12 | Prometheus lee 3 de 3 servicios y Grafana responde | Pasa |
| `t2_episodio_09_final` | `acaea80` | 14 | 593 productos sin token, login propio y CORS | Pasa |
| `t2_episodio_10_final` | `d41ceb9` | 23 | Respuesta perdida: 2 cobros sin clave y 1 con ella; `UNKNOWN` reconciliado a `APPROVED` | Pasa |
| `especial_ia_final` | `5d74792` | 17 | Chat por Kong con el LLM desactivado; con `claude-haiku-4-5`, 4 respuestas iguales al catálogo | Pasa |

Las ramas de T1 · 2, 4, 5 y 6 compilan, pero todavía no tienen tests: llegan en T1 · 7.

**Invariante:** sin `AYUDA_EPISODIO.md`, el código de `especial_ia_final` es idéntico al de `main`. Solo difieren `README.md`, `docs/` y `scripts/episodios/`,
que documentan las ramas (`git diff --stat main especial_ia_final`).

## Arreglo posterior: healthcheck del `auth-server`

El healthcheck usaba `wget`, que no viene en la imagen JRE, y el contenedor quedaba siempre `unhealthy`. Ahora usa `bash`.
Se comprobó en cada rama final levantando solo `auth-server` con `docker compose up --build --wait`, con el puerto publicado
en el 19000. No se repitieron los tests ni el humo completo, porque solo cambia `docker-compose.yml`.

| Rama final | Commit del arreglo | Estado de `auth-server` |
| --- | --- | --- |
| `t2_episodio_06_final` | `ea242b9` | `healthy` |
| `t2_episodio_07_final` | `35d02ec` | `healthy` |
| `t2_episodio_08_final` | `0d39215` | `healthy` |
| `t2_episodio_09_final` | `0fcc4a9` | `healthy` |
| `t2_episodio_10_final` | `b555675` | `healthy` |
| `especial_ia_final` | `cd73205` | `healthy` |
