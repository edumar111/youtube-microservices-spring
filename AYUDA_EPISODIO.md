# T2 · 5 — OpenTelemetry

- Rama base: `t2_episodio_05_base`
- Rama final: `t2_episodio_05_final`

## Objetivo

Seguir una petición a través de los tres servicios. Micrometer Tracing genera las trazas, OpenTelemetry las envía por OTLP
y Jaeger las muestra. `RestClient` propaga la cabecera `traceparent`, que es lo que une los tramos en una sola traza.

En Spring Boot 4 hace falta el módulo `spring-boot-micrometer-tracing-opentelemetry`: con solo el bridge y el exportador
no se envía nada.

> Los comentarios `Ep. N` del código usan la numeración original del curso, que no coincide con la de los videos.

## Cómo usar

```bash
git checkout t2_episodio_05_base                    # el proyecto al empezar el video
git diff t2_episodio_05_base..t2_episodio_05_final                # todo lo que cambia
git checkout t2_episodio_05_final                   # el proyecto al terminar
```

## Archivos

| Estado | Archivo | Añadidas | Quitadas |
| --- | --- | ---: | ---: |
| modificado | `customer-service/pom.xml` | 14 | 0 |
| modificado | `customer-service/src/main/resources/application.yml` | 9 | 0 |
| nuevo | `docker-compose.observability.yml` | 24 | 0 |
| modificado | `product-service/pom.xml` | 16 | 0 |
| modificado | `product-service/src/main/resources/application.yml` | 10 | 0 |
| modificado | `shopping-service/pom.xml` | 14 | 0 |
| modificado | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/config/HttpClientConfig.java` | 9 | 0 |
| modificado | `shopping-service/src/main/resources/application.yml` | 9 | 0 |

## Código que se modifica

### `customer-service/pom.xml`

````diff
@@ -33,6 +33,20 @@
             <artifactId>spring-boot-starter-actuator</artifactId>
         </dependency>
 
+<!-- Ep. 10: Tracing distribuido con Micrometer + OpenTelemetry (OTLP) -->
+        <!-- Boot 4 separó la autoconfiguración de tracing en su propio módulo: sin él no se exporta nada -->
+        <dependency>
+            <groupId>org.springframework.boot</groupId>
+            <artifactId>spring-boot-micrometer-tracing-opentelemetry</artifactId>
+        </dependency>
+        <dependency>
+            <groupId>io.micrometer</groupId>
+            <artifactId>micrometer-tracing-bridge-otel</artifactId>
+        </dependency>
+        <dependency>
+            <groupId>io.opentelemetry</groupId>
+            <artifactId>opentelemetry-exporter-otlp</artifactId>
+        </dependency>
         <dependency>
             <groupId>com.h2database</groupId>
             <artifactId>h2</artifactId>
````

### `customer-service/src/main/resources/application.yml`

````diff
@@ -19,6 +19,15 @@ server:
   port: 8092
 
 management:
+  tracing:
+    sampling:
+      probability: 1.0
+  opentelemetry:
+    tracing:
+      export:
+        otlp:
+          # OTEL_EXPORTER_OTLP_ENDPOINT es la URL base del colector (estándar de OpenTelemetry)
+          endpoint: ${OTEL_EXPORTER_OTLP_ENDPOINT:http://localhost:4318}/v1/traces
   endpoints:
     web:
       exposure:
````

### `product-service/pom.xml`

````diff
@@ -33,6 +33,22 @@
             <artifactId>spring-boot-starter-actuator</artifactId>
         </dependency>
 
+<!-- Ep. 10: Tracing distribuido con Micrometer + OpenTelemetry (OTLP) -->
+        <!-- Boot 4 separó la autoconfiguración de tracing en su propio módulo: sin él no se exporta nada -->
+        <dependency>
+            <groupId>org.springframework.boot</groupId>
+            <artifactId>spring-boot-micrometer-tracing-opentelemetry</artifactId>
+        </dependency>
+        <dependency>
+            <groupId>io.micrometer</groupId>
+            <artifactId>micrometer-tracing-bridge-otel</artifactId>
+        </dependency>
+        <dependency>
+            <groupId>io.opentelemetry</groupId>
+            <artifactId>opentelemetry-exporter-otlp</artifactId>
+        </dependency>
+
+
         <dependency>
             <groupId>com.h2database</groupId>
             <artifactId>h2</artifactId>
````

### `product-service/src/main/resources/application.yml`

````diff
@@ -21,6 +21,16 @@ server:
   port: 8091
 
 management:
+  # Ep. 10: tracing distribuido
+  tracing:
+    sampling:
+      probability: 1.0
+  opentelemetry:
+    tracing:
+      export:
+        otlp:
+          # OTEL_EXPORTER_OTLP_ENDPOINT es la URL base del colector (estándar de OpenTelemetry)
+          endpoint: ${OTEL_EXPORTER_OTLP_ENDPOINT:http://localhost:4318}/v1/traces
   endpoints:
     web:
       exposure:
````

### `shopping-service/pom.xml`

````diff
@@ -33,6 +33,20 @@
             <artifactId>spring-boot-starter-actuator</artifactId>
         </dependency>
 
+<!-- Ep. 10: Tracing distribuido con Micrometer + OpenTelemetry (OTLP) -->
+        <!-- Boot 4 separó la autoconfiguración de tracing en su propio módulo: sin él no se exporta nada -->
+        <dependency>
+            <groupId>org.springframework.boot</groupId>
+            <artifactId>spring-boot-micrometer-tracing-opentelemetry</artifactId>
+        </dependency>
+        <dependency>
+            <groupId>io.micrometer</groupId>
+            <artifactId>micrometer-tracing-bridge-otel</artifactId>
+        </dependency>
+        <dependency>
+            <groupId>io.opentelemetry</groupId>
+            <artifactId>opentelemetry-exporter-otlp</artifactId>
+        </dependency>
         <!-- Ep. 8: Resilience4j (circuit breaker, retry, timeout, fallback) -->
         <dependency>
             <groupId>io.github.resilience4j</groupId>
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/config/HttpClientConfig.java`

````diff
@@ -2,6 +2,7 @@ package academy.digitallab.onlinestore.shopping.infrastructure.config;
 
 import academy.digitallab.onlinestore.shopping.infrastructure.adapter.out.client.CustomerHttpClient;
 import academy.digitallab.onlinestore.shopping.infrastructure.adapter.out.client.ProductHttpClient;
+import io.micrometer.observation.ObservationRegistry;
 import org.springframework.beans.factory.annotation.Value;
 import org.springframework.context.annotation.Bean;
 import org.springframework.context.annotation.Configuration;
@@ -29,6 +30,13 @@ public class HttpClientConfig {
     @Value("${clients.timeout.read-ms:2000}")
     private long readTimeoutMs;
 
+    /** Ep. 10 — con él, RestClient crea un span por llamada y propaga la cabecera traceparent. */
+    private final ObservationRegistry observationRegistry;
+
+    public HttpClientConfig(ObservationRegistry observationRegistry) {
+        this.observationRegistry = observationRegistry;
+    }
+
     private <T> T createClient(String baseUrl, Class<T> clientType) {
         SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
         requestFactory.setConnectTimeout(Duration.ofMillis(connectTimeoutMs));
@@ -37,6 +45,7 @@ public class HttpClientConfig {
         RestClient restClient = RestClient.builder()
                 .baseUrl(baseUrl)
                 .requestFactory(requestFactory)
+                .observationRegistry(observationRegistry)
                 .build();
         return HttpServiceProxyFactory.builderFor(RestClientAdapter.create(restClient))
                 .build()
````

### `shopping-service/src/main/resources/application.yml`

````diff
@@ -59,6 +59,15 @@ resilience4j:
         wait-duration: 300ms
 
 management:
+  tracing:
+    sampling:
+      probability: 1.0
+  opentelemetry:
+    tracing:
+      export:
+        otlp:
+          # OTEL_EXPORTER_OTLP_ENDPOINT es la URL base del colector (estándar de OpenTelemetry)
+          endpoint: ${OTEL_EXPORTER_OTLP_ENDPOINT:http://localhost:4318}/v1/traces
   endpoints:
     web:
       exposure:
````

## Código nuevo

### `docker-compose.observability.yml`

````yaml
# Ep. 10 — Observabilidad: Jaeger (trazas).
#   docker compose -f docker-compose.yml -f docker-compose.observability.yml up -d
# UI: Jaeger http://localhost:16686
services:
  jaeger:
    image: jaegertracing/all-in-one:1.62.0
    environment:
      COLLECTOR_OTLP_ENABLED: "true"
    ports:
      - "16686:16686"   # UI
      - "4317:4317"     # OTLP gRPC
      - "4318:4318"     # OTLP HTTP

  product-service:
    environment:
      OTEL_EXPORTER_OTLP_ENDPOINT: http://jaeger:4318

  customer-service:
    environment:
      OTEL_EXPORTER_OTLP_ENDPOINT: http://jaeger:4318

  shopping-service:
    environment:
      OTEL_EXPORTER_OTLP_ENDPOINT: http://jaeger:4318
````

## Probar

```bash
docker compose -f docker-compose.yml -f docker-compose.kong.yml -f docker-compose.observability.yml up --build -d
curl http://localhost:8000/invoices/1
open http://localhost:16686                        # Jaeger: servicio shopping-service
docker compose -f docker-compose.yml -f docker-compose.kong.yml -f docker-compose.observability.yml down -v
```

Resultado esperado: una traza de `GET /invoices/{id}` con tramos de `shopping-service`, `customer-service` y
`product-service`.
