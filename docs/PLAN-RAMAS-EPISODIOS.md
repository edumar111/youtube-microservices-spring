# Plan: ramas `base` y `final` por episodio

> **Estado: ejecutado** (25 de diciembre de 2026). Se conserva como registro de cómo se planificaron las ramas; describe el
> repositorio antes de reconstruirlas. El resultado está en [`VERIFICACION-RAMAS.md`](VERIFICACION-RAMAS.md) y la tabla de ramas,
> en el [`README`](../README.md).

Repositorio: `youtube-microservices-spring` (curso "Microservicios Modernos con Spring Boot 4 y Java 25", Digital Lab Academy).
Preparado el 24 de diciembre de 2026 a partir de la lectura de `main` y de las 16 ramas existentes. Nada de este plan se compiló: el entorno donde se escribió no tiene JDK 25, Maven Central ni Docker.

## Cómo usar este archivo con Claude Code

Abre Claude Code dentro del repositorio `youtube-microservices-spring` y dale esta instrucción:

> Lee `PLAN-RAMAS-EPISODIOS.md` completo y ejecútalo por fases. Antes de empezar, hazme las preguntas de la sección "Decisiones de Eduardo". No hagas push ni borres ramas sin que yo lo pida. Después de cada rama final, corre la verificación indicada y detente si falla.

## 1. Objetivo

Cada episodio con código tiene que quedar con:

- una rama **base**: el proyecto tal como empieza el video;
- una rama **final**: el proyecto tal como termina el video, compilando y con sus tests en verde;
- un archivo **`AYUDA_EPISODIO.md`** en la raíz de ambas ramas, con el código que se añade o se modifica en ese episodio.

El alumno hace `git checkout <base>`, sigue el video y compara con `<final>`. Eduardo graba sobre la base y usa la ayuda como guion de código.

## 2. Por qué no sirven las ramas actuales

Las ramas `01-multimodulo` a `16-frontend` forman una cadena lineal, pero se armaron añadiendo archivos ya terminados. No son el proyecto tal como estaba en cada episodio. Evidencia:

| Hecho | Consecuencia |
| --- | --- |
| El POM raíz lista los 5 módulos (`auth-server`, `product-service`, `customer-service`, `shopping-service`, `assistant`) desde `01-multimodulo` | Las primeras ramas no compilan: los módulos no existen |
| `product-service/pom.xml` en `02-hexagonal` ya incluye resource server, Kafka, OpenTelemetry, Prometheus y Testcontainers | El episodio de hexagonal muestra dependencias de 9 episodios después |
| `product-service/src/main/resources/application.yml` en `05-testcontainers` ya trae los bloques "Ep. 11" y "Ep. 12" | La configuración no corresponde al episodio |
| `07-comunicacion` trae `InvoiceService` usando `OutboxPort`, que aparece recién en `12-saga-outbox` | La rama 07 no compila sola |
| `07-comunicacion` ya tiene `@Retry` y `@CircuitBreaker` en `ProductClientAdapter`; `08-resilience4j` solo añade `ResilienceFallbackTest` | El episodio de resiliencia no muestra ningún cambio de código |
| `05-testcontainers` y `06-config` tienen el mismo árbol | El episodio de configuración no tiene diff |
| `customer-service` y `shopping-service` aparecen juntos en `07-comunicacion` | No hay estado "tres servicios sin comunicación" |
| `main` tiene 43 archivos cambiados después de `16-frontend` (catálogo, `imageUrl`, catálogo público, login, arreglos de Dockerfile y de Kong) | Esos arreglos no están en ninguna rama de episodio |

Un `git diff` entre dos ramas actuales muestra archivos nuevos y casi ninguna modificación. Lo que el curso necesita enseñar son justamente las modificaciones.

## 3. Convenciones

- Nombres: `t1_episodio_04_base`, `t1_episodio_04_final`, `t2_episodio_07_base`, `t2_episodio_07_final`. Episodio especial: `especial_ia_base`, `especial_ia_final`.
- La rama base de un episodio tiene el mismo código que la rama final del episodio anterior con código en la línea principal.
- `AYUDA_EPISODIO.md` es el último commit de cada rama (`docs: ayuda del episodio`). El mismo archivo va en base y en final.
- Un commit de código por episodio en la línea principal, con el formato que ya usa el repo: `feat(t1-ep04): product-service con arquitectura hexagonal`.
- Las ramas antiguas (`01-multimodulo` … `16-frontend`) no se tocan hasta que Eduardo decida qué hacer con ellas.
- No se hace push ni se reescribe `main` sin permiso explícito.
- Autor de los commits: la identidad de git que ya esté configurada en la máquina de Eduardo.

## 4. Método

Reconstruir hacia atrás desde `main`, que es el único estado verificado, y volver a construir hacia adelante:

1. Crear un worktree de trabajo: `git worktree add ../yms-episodios main`.
2. Para cada episodio de la tabla de la sección 5, en orden, construir el árbol de su rama final tomando de `main` solo lo que pertenece a ese episodio y a los anteriores.
3. Guía para saber de qué episodio es cada bloque: los 65 comentarios `Ep. N` del código (sección 7) y el archivo `docs/PLAN-IMPLEMENTACION.md`. Ojo: esos números son los de los 15 episodios originales; la equivalencia con los videos nuevos está en la sección 5.
4. Verificar la rama final (sección 8). Si falla, se arregla en esa rama antes de seguir.
5. Crear la rama base del episodio siguiente desde ese mismo commit de código.
6. Generar `AYUDA_EPISODIO.md` (sección 6) y añadirlo a base y final.
7. Invariante de cierre: el árbol de `especial_ia_final` debe ser igual al de `main` (salvo `AYUDA_EPISODIO.md` y la subida de versión de la fase 0). Comprobar con `git diff main especial_ia_final --stat`.

Reglas al quitar código de episodios posteriores:

- Si un bloque está marcado `Ep. N` y N es posterior al episodio en construcción, se quita completo: dependencia del POM, propiedades del YAML, clases, tests y servicios de Compose.
- Los Dockerfile copian los POM de los módulos; en cada estado deben copiar solo los módulos que existen en ese estado.
- El POM raíz lista solo los módulos que existen en ese estado.
- `schema.sql` y `data.sql` de cada servicio solo traen las tablas y columnas del estado (por ejemplo, `outbox_event` e `imageUrl` llegan más tarde).
- Los arreglos que `main` hizo después de `16-frontend` se asignan al episodio que introdujo el archivo arreglado, salvo lo que es del frontend y del catálogo, que va a T2 · 9.

## 5. Episodios

Línea principal: cada final es la base del siguiente. "Original" es el número de episodio en los comentarios del código.

### Temporada 1

| Video | Título | Original | Rama final contiene | Estado |
| --- | --- | --- | --- | --- |
| T1 · 1 | Microservicios en 2026 | — | Sin ramas. Se graba sobre `main` | Sin código |
| T1 · 2 | Tu primer microservicio en 10 minutos | 1 | POM padre con un solo módulo (`product-service`), Maven Wrapper, `ProductServiceApplication` y un endpoint `GET /products` con datos en memoria | **Escribir**: hoy la rama 01 no tiene ningún servicio |
| T1 · 3 | Lo nuevo de Spring Boot 4 | — | Sin ramas. El guion es la sección 6 de `docs/PLAN-IMPLEMENTACION.md` | Sin código |
| T1 · 4 | Arquitectura hexagonal | 2 | `product-service` hexagonal completo: dominio, puertos, adaptadores web y de persistencia, `GlobalExceptionHandler` con `ProblemDetail`, H2 con `schema.sql` y `data.sql`. Dependencias: web, data-jpa, validation, actuator, h2 | Quitar de `main` |
| T1 · 5 | De uno a tres servicios: Customer y Shopping | 7 (parte) | `customer-service` completo. `shopping-service` con facturas e ítems que guardan solo `customerId` y `productId`, **sin** puertos ni adaptadores de cliente | **Escribir** la versión de Shopping sin clientes |
| T1 · 6 | Docker y Compose | 3 y 4 | Dockerfile multi-stage de los tres servicios, `docker-compose.yml` con PostgreSQL y los tres servicios, `docker/init-databases.sql`, perfil `postgres` y driver | Quitar de `main` |
| T1 · 7 | Testcontainers | 5 | Dependencias de Testcontainers 2, `ProductServiceIntegrationTest`, `CustomerServiceIntegrationTest`, `ShoppingServiceIntegrationTest` (sin la parte de saga) | Quitar de `main` |
| T1 · 8 | Configuración sin dolor | 6 | Configuración 12-Factor: perfiles `local` y `postgres`, variables de entorno con valores por defecto | **Decidir**: hoy no hay diff. Ver decisión 2 |
| T1 · 9 | Virtual threads | — | `spring.threads.virtual.enabled=true` en los tres servicios (hoy está desde el inicio: quitarlo de los estados anteriores), un endpoint lento bajo el perfil `demo` y un script de carga en `scripts/carga/` | **Escribir** |
| T1 · 10 | GraalVM | — | Rama **lateral** desde T1 · 9 final: perfil `native` en `product-service`, instrucciones de `./mvnw -Pnative native:compile`. No entra en la línea principal | **Escribir** |

### Temporada 2

| Video | Título | Original | Rama final contiene | Estado |
| --- | --- | --- | --- | --- |
| T2 · 1 | Adiós Feign, adiós Eureka | 7 | Base = T1 · 9 final. En Shopping: `ProductClientPort`, `CustomerClientPort`, adaptadores, `ProductHttpClient`, `CustomerHttpClient`, `HttpClientConfig`, factura enriquecida (con el arreglo de `getProductId`) y descuento de stock por HTTP después de guardar la factura | **Escribir** el descuento síncrono: `main` ya lo reemplazó por la saga. El comentario de `ProductClientAdapter` (línea 54) describe la inconsistencia que debe quedar a la vista |
| T2 · 2 | Retry | 8 (parte) | Dependencia `resilience4j-spring-boot4`, `@Retry` con `fallbackMethod` en los adaptadores, configuración de retry en `application.yml`. Además, el retry nativo de Spring 7 (`@Retryable`) en una sola llamada, para comparar | **Escribir**: separar el retry del circuit breaker y añadir el nativo |
| T2 · 3 | Resilience4j | 8 (resto) | `@CircuitBreaker`, su configuración, timeouts en `HttpClientConfig`, endpoints de Actuator y `ResilienceFallbackTest` | Quitar de `main` |
| T2 · 4 | Kong | 9 | `kong/kong.yml` (rutas, rate limiting, correlation-id; sin la ruta del asistente ni el CORS de la SPA) y `docker-compose.kong.yml` | Quitar de `main` |
| T2 · 5 | OpenTelemetry | 10 | Dependencias de tracing en los tres servicios, configuración de tracing y Jaeger en `docker-compose.observability.yml` (solo Jaeger) | Quitar de `main` |
| T2 · 6 | Seguridad con OAuth2 y JWT | 11 | Módulo `auth-server`, los tres servicios como resource servers, `SecurityConfig`, `BearerTokenRelayInterceptor`, `ProductSecurityWebTest`, auth-server en Compose | Quitar de `main` |
| T2 · 7 | Kafka, Saga y Outbox | 12 | Kafka en Compose, `OutboxPort`, `outbox_event`, `OutboxRelay`, eventos, listeners en Product y Shopping, `SagaConfig`, `ProductSagaKafkaTest`; se elimina el descuento síncrono de T2 · 1 | Quitar de `main` |
| T2 · 8 | Métricas y alertas | 13 | `micrometer-registry-prometheus`, Prometheus y Grafana en Compose, `observability/` completo | Quitar de `main` |
| T2 · 9 | Todo el sistema con un comando | 14 y 16 | `docker-compose.all.yml`, `Makefile`, y todo lo que `main` añadió para la tienda: cliente PKCE `store-spa`, CORS en Kong, catálogo público, página de login, catálogo de 593 productos e `imageUrl`. Es `main` sin el módulo `assistant` | Quitar de `main` |
| T2 · 10 | El cobro duplicado (PAY-017) | — | Rama **lateral** desde T2 · 9 final: `payment-service` con un proveedor de pagos simulado que cobra y pierde la respuesta | **Diseñar con Eduardo** antes de escribir. Fuera de la primera pasada |
| Especial | Asistente de compras con Spring AI | 15 | Base = T2 · 9 final. Final = `main`: módulo `assistant`, ruta en Kong, `docker-compose.assistant.yml` | Igual a `main` |
| Especial | Outbox con CDC: del sondeo a Debezium | — | Rama **lateral** desde T2 · 9 final: Debezium sustituye a `OutboxRelay`. Añadido el 28 de diciembre de 2026, fuera del plan inicial | Hecho |

Total: 16 estados en la línea principal y 2 ramas laterales. De los 16, hay 5 que no existen hoy en ninguna parte y hay que escribir (T1 · 2, T1 · 5, T1 · 9, T2 · 1 y T2 · 2); el resto sale de quitarle a `main` lo que sobra.

## 6. `AYUDA_EPISODIO.md`

Estructura fija:

1. **Título y ramas**: video, título, rama base y rama final.
2. **Objetivo**: dos o tres líneas escritas a mano.
3. **Cómo usar**: `git checkout <base>`, y para comparar `git diff <base>..<final>`.
4. **Archivos**: tabla generada con `git diff --numstat --name-status <base-código> <final-código>`: estado (nuevo, modificado, eliminado), ruta, líneas añadidas y quitadas.
5. **Código que se modifica**: para cada archivo modificado, el diff completo en un bloque `diff`.
6. **Código nuevo**: para cada archivo nuevo de hasta 150 líneas, el contenido completo en un bloque con su lenguaje; los más largos se listan con `git show <final>:<ruta>`.
7. **Probar**: los comandos exactos del episodio y el resultado esperado.

Dejar el generador en `scripts/episodios/generar_ayuda.sh <base> <final>` para poder regenerar la ayuda cuando cambie una rama. Las secciones 2 y 7 se mantienen en un archivo por episodio (`scripts/episodios/notas/t1_episodio_04.md`) que el generador incluye.

## 7. Marcas `Ep. N` en `main`

Resumen de dónde están los 65 comentarios, por episodio original. Lista completa: `git grep -n -i -E 'Ep\. ?[0-9]+' main -- '*.xml' '*.yml' '*.java' '*.sql' Makefile`.

| Original | Dónde |
| --- | --- |
| 8 | `shopping-service/pom.xml` (resilience4j), `application.yml` de Shopping (bloque final), `ProductClientAdapter`, `CustomerClientAdapter`, `HttpClientConfig` (timeouts), `ResilienceFallbackTest` |
| 9 | `kong/kong.yml`, `docker-compose.kong.yml` |
| 10 | Los tres `pom.xml` (tracing), `application.yml` de Product, `docker-compose.observability.yml` |
| 11 | Los tres `pom.xml` (resource server), los tres `application.yml`, los tres `SecurityConfig`, `BearerTokenRelayInterceptor`, `auth-server/`, `ProductSecurityWebTest`, `docker-compose.yml` |
| 12 | `pom.xml` de Product y Shopping (Kafka), sus `application.yml`, `InvoiceService`, `InvoiceUseCase`, `OutboxPort`, eventos, `OutboxRelay`, `StockProcessedListener`, `SagaConfig`, `InvoiceCreatedListener`, `SagaEvents`, `schema.sql` de Shopping, `ProductSagaKafkaTest`, `ShoppingServiceIntegrationTest`, `docker-compose.yml` (Kafka) |
| 13 | Los tres `pom.xml` (Prometheus), `docker-compose.observability.yml`, `observability/prometheus/` |
| 14 | `Makefile`, `docker-compose.all.yml` |
| 15 | `assistant/`, `kong/kong.yml` (ruta del asistente), `docker-compose.assistant.yml` |

Lo que no tiene marca (Testcontainers, perfiles, Docker, virtual threads, `imageUrl`, catálogo) se asigna con la tabla de la sección 5.

## 8. Verificación de cada rama final

```bash
export JAVA_HOME=<ruta al JDK 25>
./mvnw -q clean verify                      # siempre; Docker encendido desde T1 · 7
```

Desde T1 · 6, además, prueba de humo con Compose:

```bash
docker compose up --build -d                # o el archivo de compose del episodio
curl -s http://localhost:8091/products | head -c 300
docker compose down -v
```

Desde T2 · 4 la llamada va por Kong (`http://localhost:8000/products`); desde T2 · 6 con token (`make token` a partir de T2 · 9, antes con el `curl` de client_credentials).

Registrar el resultado de cada rama en `docs/VERIFICACION-RAMAS.md`: rama, commit, tests ejecutados, resultado, fecha. Una rama que no pasa no se da por terminada.

Número de tests esperado al final (`especial_ia_final`): los mismos que hoy pasan en `main` (15 según `docs/PLAN-IMPLEMENTACION.md`; contarlos antes de empezar). En los estados intermedios habrá menos, porque `ProductSecurityWebTest`, `ProductSagaKafkaTest` y `ResilienceFallbackTest` llegan con su episodio.

## 9. Fases

| Fase | Trabajo | Sale con |
| --- | --- | --- |
| 0 | Subir de Spring Boot 4.0.8 a 4.2.0 en una rama `upgrade/spring-boot-4.2` y correr `./mvnw clean verify`. Revisar Spring AI y Resilience4j, que tienen su propia compatibilidad | `main` actualizado, si Eduardo lo aprueba |
| 1 | Línea principal de la temporada 1: T1 · 2, 4, 5, 6, 7, 8, 9 | 14 ramas y 7 ayudas |
| 2 | Línea principal de la temporada 2: T2 · 1 a 9, y el especial | 20 ramas y 10 ayudas; invariante con `main` comprobado |
| 3 | Ramas laterales: GraalVM (T1 · 10) | 2 ramas y 1 ayuda |
| 4 | PAY-017 (T2 · 10), después de diseñarlo con Eduardo | 2 ramas y 1 ayuda |
| 5 | Actualizar `README.md` y `docs/PLAN-IMPLEMENTACION.md` con la tabla de ramas nuevas; decidir el destino de las ramas antiguas; push | Repositorio publicado |

La fase 0 va primero: si la subida de versión se hace después, hay que repetirla en cada rama.

## 10. Decisiones de Eduardo

1. **Fase 0**: ¿subir a Spring Boot 4.2.0 antes de reconstruir, o reconstruir sobre 4.0.8?
2. **T1 · 8 (configuración)**: hoy no hay cambio de código entre las ramas 05 y 06. Propuesta: que T1 · 6 deje la conexión a PostgreSQL con valores fijos en el perfil `postgres`, y que T1 · 8 los pase a variables de entorno con valores por defecto y separe el perfil `local`. ¿Vale, o el video se queda sin ramas y explica la configuración que ya existe?
3. **T1 · 5 (Shopping sin clientes)**: implica escribir una versión de `InvoiceService` que solo guarda identificadores. ¿Vale, o Shopping entra recién en T2 · 1 y T1 · 5 se queda solo con Customer?
4. **T2 · 1 (descuento síncrono)**: hay que volver a escribir el descuento de stock por HTTP que la saga reemplazó, con su inconsistencia a propósito. ¿De acuerdo?
5. **Ramas antiguas**: ¿se quedan, se renombran con prefijo `legacy/` o se borran al terminar?
6. **PAY-017**: diseño del `payment-service` y del proveedor simulado.

## 11. Fuera de alcance

- El repositorio `youtube-frontend-angular` no cambia. El frontend es un extra para ver el sistema funcionando.
- No se cambia el gateway: se mantiene Kong 3.9 (última imagen abierta).
- No se añade Kubernetes, Eureka, Config Server ni Keycloak.
