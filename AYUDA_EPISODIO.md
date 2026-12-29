# T2 · 10 — El cobro duplicado (PAY-017)

- Rama base: `t2_episodio_10_base`
- Rama final: `t2_episodio_10_final`

## Objetivo

Ver cómo un cliente acaba pagando dos veces cuando el proveedor cobra pero su respuesta se pierde, y evitarlo con una clave
de idempotencia, el estado `UNKNOWN` y una reconciliación periódica. Es una rama lateral que sale del episodio 9: la saga y
`shopping-service` no cambian.

- `payment-provider` simula el proveedor externo. Guarda los cobros en memoria y puede cobrar sin responder a tiempo.
- `payment-service` guarda el pago con su clave antes de cobrar y reintenta siempre con la misma clave.

> Los comentarios `Ep. N` del código usan la numeración original del curso, que no coincide con la de los videos.

## Cómo usar

```bash
git checkout t2_episodio_10_base                    # el proyecto al empezar el video
git diff t2_episodio_10_base..t2_episodio_10_final                # todo lo que cambia
git checkout t2_episodio_10_final                   # el proyecto al terminar
```

## Archivos

| Estado | Archivo | Añadidas | Quitadas |
| --- | --- | ---: | ---: |
| modificado | `README.md` | 5 | 1 |
| modificado | `auth-server/Dockerfile` | 2 | 0 |
| modificado | `customer-service/Dockerfile` | 2 | 0 |
| modificado | `docker-compose.kong.yml` | 2 | 0 |
| modificado | `docker-compose.observability.yml` | 4 | 0 |
| modificado | `docker-compose.yml` | 35 | 1 |
| modificado | `docker/init-databases.sql` | 1 | 0 |
| modificado | `kong/kong.yml` | 8 | 0 |
| modificado | `observability/prometheus/prometheus.yml` | 4 | 0 |
| nuevo | `payment-provider/Dockerfile` | 23 | 0 |
| nuevo | `payment-provider/pom.xml` | 47 | 0 |
| nuevo | `payment-provider/src/main/java/academy/digitallab/onlinestore/paymentprovider/Charge.java` | 8 | 0 |
| nuevo | `payment-provider/src/main/java/academy/digitallab/onlinestore/paymentprovider/ChargeController.java` | 67 | 0 |
| nuevo | `payment-provider/src/main/java/academy/digitallab/onlinestore/paymentprovider/ChargeLedger.java` | 52 | 0 |
| nuevo | `payment-provider/src/main/java/academy/digitallab/onlinestore/paymentprovider/LostResponses.java` | 42 | 0 |
| nuevo | `payment-provider/src/main/java/academy/digitallab/onlinestore/paymentprovider/PaymentProviderApplication.java` | 16 | 0 |
| nuevo | `payment-provider/src/main/resources/application.yml` | 13 | 0 |
| nuevo | `payment-provider/src/test/java/academy/digitallab/onlinestore/paymentprovider/ChargeLedgerTest.java` | 39 | 0 |
| nuevo | `payment-service/Dockerfile` | 23 | 0 |
| nuevo | `payment-service/pom.xml` | 106 | 0 |
| nuevo | `payment-service/src/main/java/academy/digitallab/onlinestore/payment/PaymentServiceApplication.java` | 12 | 0 |
| nuevo | `payment-service/src/main/java/academy/digitallab/onlinestore/payment/domain/exception/InvoiceNotPayableException.java` | 9 | 0 |
| nuevo | `payment-service/src/main/java/academy/digitallab/onlinestore/payment/domain/exception/NotFoundException.java` | 8 | 0 |
| nuevo | `payment-service/src/main/java/academy/digitallab/onlinestore/payment/domain/exception/ProviderNoResponseException.java` | 9 | 0 |
| nuevo | `payment-service/src/main/java/academy/digitallab/onlinestore/payment/domain/model/Invoice.java` | 21 | 0 |
| nuevo | `payment-service/src/main/java/academy/digitallab/onlinestore/payment/domain/model/Payment.java` | 27 | 0 |
| nuevo | `payment-service/src/main/java/academy/digitallab/onlinestore/payment/domain/model/PaymentStatus.java` | 10 | 0 |
| nuevo | `payment-service/src/main/java/academy/digitallab/onlinestore/payment/domain/port/in/PaymentUseCase.java` | 14 | 0 |
| nuevo | `payment-service/src/main/java/academy/digitallab/onlinestore/payment/domain/port/out/InvoiceClientPort.java` | 8 | 0 |
| nuevo | `payment-service/src/main/java/academy/digitallab/onlinestore/payment/domain/port/out/PaymentProviderPort.java` | 15 | 0 |
| nuevo | `payment-service/src/main/java/academy/digitallab/onlinestore/payment/domain/port/out/PaymentRepositoryPort.java` | 22 | 0 |
| nuevo | `payment-service/src/main/java/academy/digitallab/onlinestore/payment/domain/service/PaymentService.java` | 98 | 0 |
| nuevo | `payment-service/src/main/java/academy/digitallab/onlinestore/payment/infrastructure/adapter/in/scheduler/ReconciliationJob.java` | 23 | 0 |
| nuevo | `payment-service/src/main/java/academy/digitallab/onlinestore/payment/infrastructure/adapter/in/web/GlobalExceptionHandler.java` | 22 | 0 |
| nuevo | `payment-service/src/main/java/academy/digitallab/onlinestore/payment/infrastructure/adapter/in/web/PaymentController.java` | 51 | 0 |
| nuevo | `payment-service/src/main/java/academy/digitallab/onlinestore/payment/infrastructure/adapter/out/client/InvoiceClientAdapter.java` | 26 | 0 |
| nuevo | `payment-service/src/main/java/academy/digitallab/onlinestore/payment/infrastructure/adapter/out/client/InvoiceHttpClient.java` | 12 | 0 |
| nuevo | `payment-service/src/main/java/academy/digitallab/onlinestore/payment/infrastructure/adapter/out/client/PaymentProviderAdapter.java` | 63 | 0 |
| nuevo | `payment-service/src/main/java/academy/digitallab/onlinestore/payment/infrastructure/adapter/out/client/ProviderHttpClient.java` | 27 | 0 |
| nuevo | `payment-service/src/main/java/academy/digitallab/onlinestore/payment/infrastructure/adapter/out/persistence/PaymentEntity.java` | 60 | 0 |
| nuevo | `payment-service/src/main/java/academy/digitallab/onlinestore/payment/infrastructure/adapter/out/persistence/PaymentJpaRepository.java` | 16 | 0 |
| nuevo | `payment-service/src/main/java/academy/digitallab/onlinestore/payment/infrastructure/adapter/out/persistence/PaymentPersistenceAdapter.java` | 56 | 0 |
| nuevo | `payment-service/src/main/java/academy/digitallab/onlinestore/payment/infrastructure/config/BearerTokenRelayInterceptor.java` | 25 | 0 |
| nuevo | `payment-service/src/main/java/academy/digitallab/onlinestore/payment/infrastructure/config/HttpClientConfig.java` | 47 | 0 |
| nuevo | `payment-service/src/main/java/academy/digitallab/onlinestore/payment/infrastructure/config/PaymentConfig.java` | 12 | 0 |
| nuevo | `payment-service/src/main/java/academy/digitallab/onlinestore/payment/infrastructure/config/SecurityConfig.java` | 29 | 0 |
| nuevo | `payment-service/src/main/resources/application.yml` | 86 | 0 |
| nuevo | `payment-service/src/main/resources/schema.sql` | 10 | 0 |
| nuevo | `payment-service/src/test/java/academy/digitallab/onlinestore/payment/AbstractPaymentTest.java` | 62 | 0 |
| nuevo | `payment-service/src/test/java/academy/digitallab/onlinestore/payment/DuplicateChargeTest.java` | 22 | 0 |
| nuevo | `payment-service/src/test/java/academy/digitallab/onlinestore/payment/FakeProvider.java` | 84 | 0 |
| nuevo | `payment-service/src/test/java/academy/digitallab/onlinestore/payment/PaymentIdempotencyTest.java` | 81 | 0 |
| modificado | `pom.xml` | 2 | 0 |
| modificado | `product-service/Dockerfile` | 2 | 0 |
| modificado | `shopping-service/Dockerfile` | 2 | 0 |

## Código que se modifica

### `README.md`

````diff
@@ -68,6 +68,8 @@ make down
 | product-service | http://localhost:8091 | catálogo (GET público) |
 | customer-service | http://localhost:8092 | clientes |
 | shopping-service | http://localhost:8093 | facturación (saga) |
+| payment-service | http://localhost:8094 | pagos |
+| payment-provider | http://localhost:8096 | proveedor de pagos simulado |
 | Jaeger (trazas) | http://localhost:16686 | OpenTelemetry |
 | Prometheus | http://localhost:9090 | métricas |
 | Grafana | http://localhost:3000 | dashboards (admin/admin) |
@@ -82,7 +84,7 @@ make down
 
 ```bash
 export JAVA_HOME=<ruta-a-tu-JDK-25>
-./mvnw clean verify        # 5 módulos, tests de integración con Testcontainers (requiere Docker)
+./mvnw clean verify        # 6 módulos, tests de integración con Testcontainers (requiere Docker)
 ```
 
 ## Ejecutar un servicio en local (sin Docker, perfil H2)
@@ -105,6 +107,8 @@ Cada microservicio usa **arquitectura hexagonal**: `domain` (modelos, puertos, c
 | product-service | 8091 | Catálogo (catálogo público; escrituras protegidas) |
 | customer-service | 8092 | Clientes y regiones |
 | shopping-service | 8093 | Facturación; saga + outbox |
+| payment-service | 8094 | Pagos; idempotencia + reconciliación |
+| payment-provider | 8096 | Proveedor simulado: cobra y puede perder la respuesta |
 
 ## 🌿 Ramas por episodio
 `main` es el estado más avanzado. Hay una rama por episodio: `01-multimodulo` … `15-spring-ai` y `16-frontend`.
````

### `auth-server/Dockerfile`

````diff
@@ -8,6 +8,8 @@ COPY auth-server/pom.xml auth-server/pom.xml
 COPY product-service/pom.xml product-service/pom.xml
 COPY customer-service/pom.xml customer-service/pom.xml
 COPY shopping-service/pom.xml shopping-service/pom.xml
+COPY payment-provider/pom.xml payment-provider/pom.xml
+COPY payment-service/pom.xml payment-service/pom.xml
 RUN --mount=type=cache,target=/root/.m2 chmod +x mvnw && ./mvnw -q -pl auth-server -am dependency:go-offline -DskipTests || true
 
 COPY auth-server/src auth-server/src
````

### `customer-service/Dockerfile`

````diff
@@ -8,6 +8,8 @@ COPY auth-server/pom.xml auth-server/pom.xml
 COPY product-service/pom.xml product-service/pom.xml
 COPY customer-service/pom.xml customer-service/pom.xml
 COPY shopping-service/pom.xml shopping-service/pom.xml
+COPY payment-provider/pom.xml payment-provider/pom.xml
+COPY payment-service/pom.xml payment-service/pom.xml
 RUN --mount=type=cache,target=/root/.m2 chmod +x mvnw && ./mvnw -q -pl customer-service -am dependency:go-offline -DskipTests || true
 
 COPY customer-service/src customer-service/src
````

### `docker-compose.kong.yml`

````diff
@@ -25,6 +25,8 @@ services:
         condition: service_started
       shopping-service:
         condition: service_started
+      payment-service:
+        condition: service_started
     healthcheck:
       test: ["CMD", "kong", "health"]
       interval: 10s
````

### `docker-compose.observability.yml`

````diff
@@ -47,3 +47,7 @@ services:
   shopping-service:
     environment:
       OTEL_EXPORTER_OTLP_ENDPOINT: http://jaeger:4318
+
+  payment-service:
+    environment:
+      OTEL_EXPORTER_OTLP_ENDPOINT: http://jaeger:4318
````

### `docker-compose.yml`

````diff
@@ -1,5 +1,5 @@
 # Docker Compose del stack (núcleo + seguridad):
-# PostgreSQL + Authorization Server + los 3 microservicios. Descubrimiento por DNS de Docker
+# PostgreSQL + Authorization Server + los microservicios. Descubrimiento por DNS de Docker
 # (sin Eureka). Configuración 12-Factor por variables de entorno. Los servicios validan JWT
 # emitidos por el auth-server (ep. 11).
 services:
@@ -126,6 +126,40 @@ services:
       customer-service:
         condition: service_started
 
+  # PAY-017 — proveedor de pagos simulado. Puerto publicado solo para la demo; no pasa por Kong
+  payment-provider:
+    build:
+      context: .
+      dockerfile: payment-provider/Dockerfile
+    ports:
+      - "8096:8096"
+
+  payment-service:
+    build:
+      context: .
+      dockerfile: payment-service/Dockerfile
+    environment:
+      SPRING_PROFILES_ACTIVE: postgres
+      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/paymentdb
+      SPRING_DATASOURCE_USERNAME: store
+      SPRING_DATASOURCE_PASSWORD: store
+      AUTH_JWK_SET_URI: http://auth-server:9000/oauth2/jwks
+      CLIENTS_SHOPPING_URL: http://shopping-service:8093
+      CLIENTS_PROVIDER_URL: http://payment-provider:8096
+      # APP_IDEMPOTENCY_ENABLED=false make up  => reproduce el cobro duplicado
+      APP_IDEMPOTENCY_ENABLED: ${APP_IDEMPOTENCY_ENABLED:-true}
+    ports:
+      - "8094:8094"
+    depends_on:
+      postgres:
+        condition: service_healthy
+      auth-server:
+        condition: service_started
+      shopping-service:
+        condition: service_started
+      payment-provider:
+        condition: service_started
+
 volumes:
   pgdata:
   kafkadata:
````

### `docker/init-databases.sql`

````diff
@@ -2,3 +2,4 @@
 CREATE DATABASE productdb;
 CREATE DATABASE customerdb;
 CREATE DATABASE shoppingdb;
+CREATE DATABASE paymentdb;
````

### `kong/kong.yml`

````diff
@@ -36,6 +36,14 @@ services:
           - /invoices
         strip_path: false
 
+  - name: payment-service
+    url: http://payment-service:8094
+    routes:
+      - name: payments
+        paths:
+          - /payments
+        strip_path: false
+
 # Rate limiting global (política local, en memoria de cada nodo Kong).
 plugins:
   - name: rate-limiting
````

### `observability/prometheus/prometheus.yml`

````diff
@@ -19,3 +19,7 @@ scrape_configs:
     metrics_path: /actuator/prometheus
     static_configs:
       - targets: ['shopping-service:8093']
+  - job_name: payment-service
+    metrics_path: /actuator/prometheus
+    static_configs:
+      - targets: ['payment-service:8094']
````

### `pom.xml`

````diff
@@ -24,6 +24,8 @@
         <module>product-service</module>
         <module>customer-service</module>
         <module>shopping-service</module>
+        <module>payment-provider</module>
+        <module>payment-service</module>
     </modules>
 
     <properties>
````

### `product-service/Dockerfile`

````diff
@@ -9,6 +9,8 @@ COPY auth-server/pom.xml auth-server/pom.xml
 COPY product-service/pom.xml product-service/pom.xml
 COPY customer-service/pom.xml customer-service/pom.xml
 COPY shopping-service/pom.xml shopping-service/pom.xml
+COPY payment-provider/pom.xml payment-provider/pom.xml
+COPY payment-service/pom.xml payment-service/pom.xml
 RUN --mount=type=cache,target=/root/.m2 chmod +x mvnw && ./mvnw -q -pl product-service -am dependency:go-offline -DskipTests || true
 
 # Código fuente y empaquetado del módulo
````

### `shopping-service/Dockerfile`

````diff
@@ -8,6 +8,8 @@ COPY auth-server/pom.xml auth-server/pom.xml
 COPY product-service/pom.xml product-service/pom.xml
 COPY customer-service/pom.xml customer-service/pom.xml
 COPY shopping-service/pom.xml shopping-service/pom.xml
+COPY payment-provider/pom.xml payment-provider/pom.xml
+COPY payment-service/pom.xml payment-service/pom.xml
 RUN --mount=type=cache,target=/root/.m2 chmod +x mvnw && ./mvnw -q -pl shopping-service -am dependency:go-offline -DskipTests || true
 
 COPY shopping-service/src shopping-service/src
````

## Código nuevo

### `payment-provider/Dockerfile`

````dockerfile
# ---------- build stage ----------
FROM eclipse-temurin:25-jdk AS build
WORKDIR /workspace

COPY .mvn .mvn
COPY mvnw pom.xml ./
COPY auth-server/pom.xml auth-server/pom.xml
COPY product-service/pom.xml product-service/pom.xml
COPY customer-service/pom.xml customer-service/pom.xml
COPY shopping-service/pom.xml shopping-service/pom.xml
COPY payment-provider/pom.xml payment-provider/pom.xml
COPY payment-service/pom.xml payment-service/pom.xml
RUN --mount=type=cache,target=/root/.m2 chmod +x mvnw && ./mvnw -q -pl payment-provider -am dependency:go-offline -DskipTests || true

COPY payment-provider/src payment-provider/src
RUN --mount=type=cache,target=/root/.m2 ./mvnw -q -pl payment-provider -am clean package -DskipTests

# ---------- runtime stage ----------
FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /workspace/payment-provider/target/*.jar app.jar
EXPOSE 8096
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
````

### `payment-provider/pom.xml`

````xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>academy.digitallab.onlinestore</groupId>
        <artifactId>youtube-microservices-spring</artifactId>
        <version>0.0.1-SNAPSHOT</version>
        <relativePath>../pom.xml</relativePath>
    </parent>

    <artifactId>payment-provider</artifactId>
    <name>payment-provider</name>
    <description>Proveedor de pagos simulado: cobra y puede perder la respuesta</description>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-actuator</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>

</project>
````

### `payment-provider/src/main/java/academy/digitallab/onlinestore/paymentprovider/Charge.java`

````java
package academy.digitallab.onlinestore.paymentprovider;

import java.math.BigDecimal;
import java.time.Instant;

/** Un cobro ya hecho: el dinero salió de la cuenta del cliente. */
public record Charge(String id, String reference, BigDecimal amount, String idempotencyKey, Instant createdAt) {
}
````

### `payment-provider/src/main/java/academy/digitallab/onlinestore/paymentprovider/ChargeController.java`

````java
package academy.digitallab.onlinestore.paymentprovider;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
public class ChargeController {

    private final ChargeLedger ledger;
    private final LostResponses lostResponses;

    public ChargeController(ChargeLedger ledger, LostResponses lostResponses) {
        this.ledger = ledger;
        this.lostResponses = lostResponses;
    }

    public record ChargeRequest(@NotBlank String reference, @NotNull @Positive BigDecimal amount) {
    }

    @PostMapping("/charges")
    public Charge charge(@RequestHeader(name = "Idempotency-Key", required = false) String key,
                         @Valid @RequestBody ChargeRequest request) {
        Charge charge = ledger.charge(request.reference(), request.amount(), key);
        lostResponses.maybeLose(charge);   // primero cobra y después pierde la respuesta
        return charge;
    }

    @GetMapping("/charges/by-key/{key}")
    public ResponseEntity<Charge> byKey(@PathVariable String key) {
        return ResponseEntity.of(ledger.findByKey(key));
    }

    /** Lo que vería el cliente en su extracto. */
    @GetMapping("/charges")
    public List<Charge> byReference(@RequestParam String reference) {
        return ledger.findByReference(reference);
    }

    /** Solo para la demo: pierde la respuesta de los próximos {@code times} cobros. */
    @PostMapping("/simulator/lose-responses")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void loseResponses(@RequestParam int times) {
        lostResponses.loseNext(times);
    }

    @ExceptionHandler(ChargeLedger.KeyReusedException.class)
    public ProblemDetail handleKeyReused(ChargeLedger.KeyReusedException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_CONTENT, ex.getMessage());
    }
}
````

### `payment-provider/src/main/java/academy/digitallab/onlinestore/paymentprovider/ChargeLedger.java`

````java
package academy.digitallab.onlinestore.paymentprovider;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/** Libro de cobros del proveedor. Con la misma clave de idempotencia nunca cobra dos veces. */
@Component
public class ChargeLedger {

    private final List<Charge> charges = new CopyOnWriteArrayList<>();
    private final Map<String, Charge> byKey = new ConcurrentHashMap<>();

    public Charge charge(String reference, BigDecimal amount, String idempotencyKey) {
        if (idempotencyKey == null) {
            return newCharge(reference, amount, null);   // sin clave, cada petición es un cobro nuevo
        }
        Charge charge = byKey.computeIfAbsent(idempotencyKey, key -> newCharge(reference, amount, key));
        if (!charge.reference().equals(reference) || charge.amount().compareTo(amount) != 0) {
            throw new KeyReusedException(idempotencyKey);
        }
        return charge;
    }

    public Optional<Charge> findByKey(String idempotencyKey) {
        return Optional.ofNullable(byKey.get(idempotencyKey));
    }

    public List<Charge> findByReference(String reference) {
        return charges.stream().filter(c -> c.reference().equals(reference)).toList();
    }

    private Charge newCharge(String reference, BigDecimal amount, String key) {
        Charge charge = new Charge("ch_" + UUID.randomUUID(), reference, amount, key, Instant.now());
        charges.add(charge);
        return charge;
    }

    /** La misma clave llegó con otra referencia u otro importe: es un error de quien llama. */
    public static class KeyReusedException extends RuntimeException {
        public KeyReusedException(String key) {
            super("Idempotency-Key reused with different data: " + key);
        }
    }
}
````

### `payment-provider/src/main/java/academy/digitallab/onlinestore/paymentprovider/LostResponses.java`

````java
package academy.digitallab.onlinestore.paymentprovider;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * El fallo del episodio: el cobro ya está hecho, pero la respuesta llega tan tarde que quien llama
 * ya se rindió por timeout. Afecta a las próximas N peticiones de cobro.
 */
@Component
public class LostResponses {

    private static final Logger log = LoggerFactory.getLogger(LostResponses.class);

    private final AtomicInteger remaining = new AtomicInteger();
    private final Duration delay;

    public LostResponses(@Value("${simulator.response-delay}") Duration delay) {
        this.delay = delay;
    }

    public void loseNext(int times) {
        remaining.set(times);
    }

    void maybeLose(Charge charge) {
        if (remaining.getAndUpdate(n -> Math.max(0, n - 1)) == 0) {
            return;
        }
        log.warn("Cobro {} hecho, pero su respuesta se pierde", charge.id());
        try {
            Thread.sleep(delay);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
````

### `payment-provider/src/main/java/academy/digitallab/onlinestore/paymentprovider/PaymentProviderApplication.java`

````java
package academy.digitallab.onlinestore.paymentprovider;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Proveedor de pagos simulado (PAY-017). Hace de sistema externo: guarda los cobros en memoria, no
 * valida nuestros tokens y no se publica en Kong.
 */
@SpringBootApplication
public class PaymentProviderApplication {

    public static void main(String[] args) {
        SpringApplication.run(PaymentProviderApplication.class, args);
    }
}
````

### `payment-provider/src/main/resources/application.yml`

````yaml
spring:
  application:
    name: payment-provider
  threads:
    virtual:
      enabled: true

server:
  port: 8096

# Más que el timeout de lectura de payment-service (2 s): la respuesta llega cuando ya nadie espera
simulator:
  response-delay: 5s
````

### `payment-provider/src/test/java/academy/digitallab/onlinestore/paymentprovider/ChargeLedgerTest.java`

````java
package academy.digitallab.onlinestore.paymentprovider;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ChargeLedgerTest {

    private final ChargeLedger ledger = new ChargeLedger();

    @Test
    void sameKeyReturnsTheOriginalCharge() {
        Charge first = ledger.charge("invoice-1", new BigDecimal("10.00"), "k1");
        Charge second = ledger.charge("invoice-1", new BigDecimal("10.0"), "k1");

        assertThat(second).isEqualTo(first);
        assertThat(ledger.findByReference("invoice-1")).hasSize(1);
    }

    @Test
    void withoutKeyEveryRequestIsANewCharge() {
        ledger.charge("invoice-1", BigDecimal.TEN, null);
        ledger.charge("invoice-1", BigDecimal.TEN, null);

        assertThat(ledger.findByReference("invoice-1")).hasSize(2);
    }

    @Test
    void sameKeyWithAnotherAmountIsRejected() {
        ledger.charge("invoice-1", BigDecimal.TEN, "k1");

        assertThatThrownBy(() -> ledger.charge("invoice-1", BigDecimal.ONE, "k1"))
                .isInstanceOf(ChargeLedger.KeyReusedException.class);
        assertThat(ledger.findByReference("invoice-1")).hasSize(1);
    }
}
````

### `payment-service/Dockerfile`

````dockerfile
# ---------- build stage ----------
FROM eclipse-temurin:25-jdk AS build
WORKDIR /workspace

COPY .mvn .mvn
COPY mvnw pom.xml ./
COPY auth-server/pom.xml auth-server/pom.xml
COPY product-service/pom.xml product-service/pom.xml
COPY customer-service/pom.xml customer-service/pom.xml
COPY shopping-service/pom.xml shopping-service/pom.xml
COPY payment-provider/pom.xml payment-provider/pom.xml
COPY payment-service/pom.xml payment-service/pom.xml
RUN --mount=type=cache,target=/root/.m2 chmod +x mvnw && ./mvnw -q -pl payment-service -am dependency:go-offline -DskipTests || true

COPY payment-service/src payment-service/src
RUN --mount=type=cache,target=/root/.m2 ./mvnw -q -pl payment-service -am clean package -DskipTests

# ---------- runtime stage ----------
FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /workspace/payment-service/target/*.jar app.jar
EXPOSE 8094
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
````

### `payment-service/pom.xml`

````xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>academy.digitallab.onlinestore</groupId>
        <artifactId>youtube-microservices-spring</artifactId>
        <version>0.0.1-SNAPSHOT</version>
        <relativePath>../pom.xml</relativePath>
    </parent>

    <artifactId>payment-service</artifactId>
    <name>payment-service</name>
    <description>Pagos sin cobros duplicados: idempotencia y reconciliación (arquitectura hexagonal)</description>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-actuator</artifactId>
        </dependency>

<!-- Ep. 10: Tracing distribuido con Micrometer + OpenTelemetry (OTLP) -->
        <!-- Boot 4 separó la autoconfiguración de tracing en su propio módulo: sin él no se exporta nada -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-micrometer-tracing-opentelemetry</artifactId>
        </dependency>
        <dependency>
            <groupId>io.micrometer</groupId>
            <artifactId>micrometer-tracing-bridge-otel</artifactId>
        </dependency>
        <dependency>
            <groupId>io.opentelemetry</groupId>
            <artifactId>opentelemetry-exporter-otlp</artifactId>
        </dependency>
<!-- Ep. 13: métricas para Prometheus -->
        <dependency>
            <groupId>io.micrometer</groupId>
            <artifactId>micrometer-registry-prometheus</artifactId>
        </dependency><!-- Ep. 11: validación de JWT como OAuth2 Resource Server -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-oauth2-resource-server</artifactId>
        </dependency>        <dependency>
            <groupId>com.h2database</groupId>
            <artifactId>h2</artifactId>
            <scope>runtime</scope>
        </dependency>
        <!-- Consola web de H2: en Boot 4 vive en su propio módulo -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-h2console</artifactId>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>org.postgresql</groupId>
            <artifactId>postgresql</artifactId>
            <scope>runtime</scope>
        </dependency>

        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-testcontainers</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.testcontainers</groupId>
            <artifactId>testcontainers-junit-jupiter</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.testcontainers</groupId>
            <artifactId>testcontainers-postgresql</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>

</project>
````

### `payment-service/src/main/java/academy/digitallab/onlinestore/payment/PaymentServiceApplication.java`

````java
package academy.digitallab.onlinestore.payment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class PaymentServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(PaymentServiceApplication.class, args);
    }
}
````

### `payment-service/src/main/java/academy/digitallab/onlinestore/payment/domain/exception/InvoiceNotPayableException.java`

````java
package academy.digitallab.onlinestore.payment.domain.exception;

/** Solo se pagan facturas confirmadas por la saga. */
public class InvoiceNotPayableException extends RuntimeException {

    public InvoiceNotPayableException(String message) {
        super(message);
    }
}
````

### `payment-service/src/main/java/academy/digitallab/onlinestore/payment/domain/exception/NotFoundException.java`

````java
package academy.digitallab.onlinestore.payment.domain.exception;

public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
````

### `payment-service/src/main/java/academy/digitallab/onlinestore/payment/domain/exception/ProviderNoResponseException.java`

````java
package academy.digitallab.onlinestore.payment.domain.exception;

/** No llegó respuesta del proveedor. No dice si el cobro se hizo. */
public class ProviderNoResponseException extends RuntimeException {

    public ProviderNoResponseException(String message, Throwable cause) {
        super(message, cause);
    }
}
````

### `payment-service/src/main/java/academy/digitallab/onlinestore/payment/domain/model/Invoice.java`

````java
package academy.digitallab.onlinestore.payment.domain.model;

import java.math.BigDecimal;
import java.util.List;

/** Lo que este servicio necesita saber de una factura de shopping-service. */
public record Invoice(Long id, String state, List<Item> items) {

    public record Item(BigDecimal quantity, BigDecimal price) {
    }

    public boolean isConfirmed() {
        return "CONFIRMED".equals(state);
    }

    public BigDecimal total() {
        return items.stream()
                .map(item -> item.quantity().multiply(item.price()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
````

### `payment-service/src/main/java/academy/digitallab/onlinestore/payment/domain/model/Payment.java`

````java
package academy.digitallab.onlinestore.payment.domain.model;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Pago de una factura. {@code idempotencyKey} nace con el pago y no cambia nunca: es lo que permite
 * reintentar sin cobrar dos veces.
 */
public record Payment(
        Long id,
        Long invoiceId,
        BigDecimal amount,
        String idempotencyKey,
        PaymentStatus status,
        String chargeId,
        Instant createdAt
) {

    public Payment approved(String newChargeId) {
        return new Payment(id, invoiceId, amount, idempotencyKey, PaymentStatus.APPROVED, newChargeId, createdAt);
    }

    public Payment unknown() {
        return new Payment(id, invoiceId, amount, idempotencyKey, PaymentStatus.UNKNOWN, null, createdAt);
    }
}
````

### `payment-service/src/main/java/academy/digitallab/onlinestore/payment/domain/model/PaymentStatus.java`

````java
package academy.digitallab.onlinestore.payment.domain.model;

public enum PaymentStatus {
    /** Guardado, todavía sin resultado del proveedor. */
    PENDING,
    /** El proveedor confirmó el cobro. */
    APPROVED,
    /** El proveedor no respondió: puede que haya cobrado y puede que no. No es un fallo. */
    UNKNOWN
}
````

### `payment-service/src/main/java/academy/digitallab/onlinestore/payment/domain/port/in/PaymentUseCase.java`

````java
package academy.digitallab.onlinestore.payment.domain.port.in;

import academy.digitallab.onlinestore.payment.domain.model.Payment;

public interface PaymentUseCase {

    /** Paga la factura. Repetir la llamada devuelve el mismo pago. */
    Payment pay(Long invoiceId);

    Payment findById(Long id);

    /** Averigua qué pasó con los pagos que se quedaron sin respuesta. */
    void reconcile();
}
````

### `payment-service/src/main/java/academy/digitallab/onlinestore/payment/domain/port/out/InvoiceClientPort.java`

````java
package academy.digitallab.onlinestore.payment.domain.port.out;

import academy.digitallab.onlinestore.payment.domain.model.Invoice;

public interface InvoiceClientPort {

    Invoice getInvoice(Long id);
}
````

### `payment-service/src/main/java/academy/digitallab/onlinestore/payment/domain/port/out/PaymentProviderPort.java`

````java
package academy.digitallab.onlinestore.payment.domain.port.out;

import academy.digitallab.onlinestore.payment.domain.model.Payment;

import java.util.Optional;

/** Las dos operaciones lanzan {@code ProviderNoResponseException} si el proveedor no contesta. */
public interface PaymentProviderPort {

    /** Cobra y devuelve el identificador del cobro. */
    String charge(Payment payment);

    /** Busca el cobro hecho con la clave del pago. */
    Optional<String> findCharge(Payment payment);
}
````

### `payment-service/src/main/java/academy/digitallab/onlinestore/payment/domain/port/out/PaymentRepositoryPort.java`

````java
package academy.digitallab.onlinestore.payment.domain.port.out;

import academy.digitallab.onlinestore.payment.domain.model.Payment;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface PaymentRepositoryPort {

    /** Guarda un pago nuevo. Vacío si la factura ya tiene uno. */
    Optional<Payment> insert(Payment payment);

    Payment update(Payment payment);

    Optional<Payment> findById(Long id);

    Optional<Payment> findByInvoiceId(Long invoiceId);

    /** Pagos {@code PENDING} o {@code UNKNOWN} creados antes de {@code limit}. */
    List<Payment> findUnresolvedBefore(Instant limit);
}
````

### `payment-service/src/main/java/academy/digitallab/onlinestore/payment/domain/service/PaymentService.java`

````java
package academy.digitallab.onlinestore.payment.domain.service;

import academy.digitallab.onlinestore.payment.domain.exception.InvoiceNotPayableException;
import academy.digitallab.onlinestore.payment.domain.exception.NotFoundException;
import academy.digitallab.onlinestore.payment.domain.exception.ProviderNoResponseException;
import academy.digitallab.onlinestore.payment.domain.model.Invoice;
import academy.digitallab.onlinestore.payment.domain.model.Payment;
import academy.digitallab.onlinestore.payment.domain.model.PaymentStatus;
import academy.digitallab.onlinestore.payment.domain.port.in.PaymentUseCase;
import academy.digitallab.onlinestore.payment.domain.port.out.InvoiceClientPort;
import academy.digitallab.onlinestore.payment.domain.port.out.PaymentProviderPort;
import academy.digitallab.onlinestore.payment.domain.port.out.PaymentRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/**
 * PAY-017 — cobra una factura una sola vez aunque se pierda la respuesta del proveedor.
 *
 * <p>Sin {@code @Transactional} a propósito: el pago y su clave tienen que quedar guardados antes de
 * llamar al proveedor. Con una sola transacción, si el proceso se cae a mitad del cobro se perdería la
 * clave, y además la conexión a la base de datos quedaría ocupada durante la llamada HTTP.
 */
@Service
public class PaymentService implements PaymentUseCase {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    private final PaymentRepositoryPort repository;
    private final InvoiceClientPort invoiceClient;
    private final PaymentProviderPort provider;
    private final Duration minAge;

    public PaymentService(PaymentRepositoryPort repository,
                          InvoiceClientPort invoiceClient,
                          PaymentProviderPort provider,
                          @Value("${app.reconciliation.min-age}") Duration minAge) {
        this.repository = repository;
        this.invoiceClient = invoiceClient;
        this.provider = provider;
        this.minAge = minAge;
    }

    @Override
    public Payment pay(Long invoiceId) {
        Optional<Payment> existing = repository.findByInvoiceId(invoiceId);
        if (existing.isPresent()) {
            return existing.get();
        }
        Invoice invoice = invoiceClient.getInvoice(invoiceId);
        if (!invoice.isConfirmed()) {
            throw new InvoiceNotPayableException("Invoice " + invoiceId + " is " + invoice.state() + ", not CONFIRMED");
        }

        // 1. Guardar el pago con su clave. 2. Cobrar. Si dos peticiones llegan a la vez, la restricción
        // única de invoice_id deja pasar a una sola y la otra devuelve el pago que ya existe.
        Payment payment = new Payment(null, invoiceId, invoice.total(), UUID.randomUUID().toString(),
                PaymentStatus.PENDING, null, Instant.now());
        return repository.insert(payment)
                .map(this::charge)
                .orElseGet(() -> repository.findByInvoiceId(invoiceId).orElseThrow());
    }

    @Override
    public Payment findById(Long id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Payment not found: " + id));
    }

    @Override
    public void reconcile() {
        for (Payment payment : repository.findUnresolvedBefore(Instant.now().minus(minAge))) {
            try {
                // Si el proveedor no conoce la clave, el cobro nunca llegó: se repite con la misma clave.
                Payment resolved = provider.findCharge(payment)
                        .map(chargeId -> repository.update(payment.approved(chargeId)))
                        .orElseGet(() -> charge(payment));
                log.info("Reconciliación: pago {} {} -> {}", payment.id(), payment.status(), resolved.status());
            } catch (RuntimeException e) {
                log.warn("Reconciliación: el pago {} sigue sin resolver ({})", payment.id(), e.toString());
            }
        }
    }

    private Payment charge(Payment payment) {
        try {
            return repository.update(payment.approved(provider.charge(payment)));
        } catch (ProviderNoResponseException e) {
            log.warn("Pago {} sin respuesta del proveedor: queda UNKNOWN ({})", payment.id(), e.getMessage());
            return repository.update(payment.unknown());
        }
    }
}
````

### `payment-service/src/main/java/academy/digitallab/onlinestore/payment/infrastructure/adapter/in/scheduler/ReconciliationJob.java`

````java
package academy.digitallab.onlinestore.payment.infrastructure.adapter.in.scheduler;

import academy.digitallab.onlinestore.payment.domain.port.in.PaymentUseCase;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Resuelve cada pocos segundos los pagos sin respuesta. Sin clave no hay nada que consultar. */
@Component
@ConditionalOnProperty(prefix = "app.idempotency", name = "enabled", havingValue = "true")
public class ReconciliationJob {

    private final PaymentUseCase paymentUseCase;

    public ReconciliationJob(PaymentUseCase paymentUseCase) {
        this.paymentUseCase = paymentUseCase;
    }

    @Scheduled(fixedDelayString = "${app.reconciliation.delay}")
    public void run() {
        paymentUseCase.reconcile();
    }
}
````

### `payment-service/src/main/java/academy/digitallab/onlinestore/payment/infrastructure/adapter/in/web/GlobalExceptionHandler.java`

````java
package academy.digitallab.onlinestore.payment.infrastructure.adapter.in.web;

import academy.digitallab.onlinestore.payment.domain.exception.InvoiceNotPayableException;
import academy.digitallab.onlinestore.payment.domain.exception.NotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    public ProblemDetail handleNotFound(NotFoundException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(InvoiceNotPayableException.class)
    public ProblemDetail handleNotPayable(InvoiceNotPayableException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
    }
}
````

### `payment-service/src/main/java/academy/digitallab/onlinestore/payment/infrastructure/adapter/in/web/PaymentController.java`

````java
package academy.digitallab.onlinestore.payment.infrastructure.adapter.in.web;

import academy.digitallab.onlinestore.payment.domain.model.Payment;
import academy.digitallab.onlinestore.payment.domain.model.PaymentStatus;
import academy.digitallab.onlinestore.payment.domain.port.in.PaymentUseCase;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentUseCase paymentUseCase;

    public PaymentController(PaymentUseCase paymentUseCase) {
        this.paymentUseCase = paymentUseCase;
    }

    public record PaymentRequest(@NotNull Long invoiceId) {
    }

    public record PaymentResponse(Long id, Long invoiceId, BigDecimal amount, PaymentStatus status, String chargeId) {
    }

    /** 200 si el cobro está confirmado; 202 si todavía no se sabe y hay que volver a consultar. */
    @PostMapping
    public ResponseEntity<PaymentResponse> pay(@Valid @RequestBody PaymentRequest request) {
        Payment payment = paymentUseCase.pay(request.invoiceId());
        HttpStatus status = payment.status() == PaymentStatus.APPROVED ? HttpStatus.OK : HttpStatus.ACCEPTED;
        return ResponseEntity.status(status).body(toResponse(payment));
    }

    @GetMapping("/{id}")
    public PaymentResponse getById(@PathVariable Long id) {
        return toResponse(paymentUseCase.findById(id));
    }

    private static PaymentResponse toResponse(Payment p) {
        return new PaymentResponse(p.id(), p.invoiceId(), p.amount(), p.status(), p.chargeId());
    }
}
````

### `payment-service/src/main/java/academy/digitallab/onlinestore/payment/infrastructure/adapter/out/client/InvoiceClientAdapter.java`

````java
package academy.digitallab.onlinestore.payment.infrastructure.adapter.out.client;

import academy.digitallab.onlinestore.payment.domain.exception.NotFoundException;
import academy.digitallab.onlinestore.payment.domain.model.Invoice;
import academy.digitallab.onlinestore.payment.domain.port.out.InvoiceClientPort;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;

@Component
public class InvoiceClientAdapter implements InvoiceClientPort {

    private final InvoiceHttpClient httpClient;

    public InvoiceClientAdapter(InvoiceHttpClient httpClient) {
        this.httpClient = httpClient;
    }

    @Override
    public Invoice getInvoice(Long id) {
        try {
            return httpClient.getInvoice(id);
        } catch (HttpClientErrorException.NotFound e) {
            throw new NotFoundException("Invoice not found: " + id);
        }
    }
}
````

### `payment-service/src/main/java/academy/digitallab/onlinestore/payment/infrastructure/adapter/out/client/InvoiceHttpClient.java`

````java
package academy.digitallab.onlinestore.payment.infrastructure.adapter.out.client;

import academy.digitallab.onlinestore.payment.domain.model.Invoice;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;

/** HTTP Interface de shopping-service. */
public interface InvoiceHttpClient {

    @GetExchange("/invoices/{id}")
    Invoice getInvoice(@PathVariable Long id);
}
````

### `payment-service/src/main/java/academy/digitallab/onlinestore/payment/infrastructure/adapter/out/client/PaymentProviderAdapter.java`

````java
package academy.digitallab.onlinestore.payment.infrastructure.adapter.out.client;

import academy.digitallab.onlinestore.payment.domain.exception.ProviderNoResponseException;
import academy.digitallab.onlinestore.payment.domain.model.Payment;
import academy.digitallab.onlinestore.payment.domain.port.out.PaymentProviderPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

import java.util.Optional;
import java.util.function.Supplier;

/**
 * Llama al proveedor con el retry nativo de Spring 7. Los reintentos usan siempre la clave del pago, así
 * que el proveedor devuelve el cobro original en vez de cobrar otra vez.
 *
 * <p>Con {@code app.idempotency.enabled=false} la clave no se envía y cada reintento es un cobro nuevo:
 * es el error que enseña el episodio.
 */
@Component
public class PaymentProviderAdapter implements PaymentProviderPort {

    private final ProviderHttpClient httpClient;
    private final boolean idempotencyEnabled;

    public PaymentProviderAdapter(ProviderHttpClient httpClient,
                                  @Value("${app.idempotency.enabled}") boolean idempotencyEnabled) {
        this.httpClient = httpClient;
        this.idempotencyEnabled = idempotencyEnabled;
    }

    @Override
    @Retryable(includes = ProviderNoResponseException.class, maxRetries = 2, delay = 200)
    public String charge(Payment payment) {
        String key = idempotencyEnabled ? payment.idempotencyKey() : null;
        var request = new ProviderHttpClient.ChargeRequest("invoice-" + payment.invoiceId(), payment.amount());
        return call(() -> httpClient.charge(key, request).id());
    }

    @Override
    public Optional<String> findCharge(Payment payment) {
        return call(() -> {
            try {
                return Optional.of(httpClient.findByKey(payment.idempotencyKey()).id());
            } catch (HttpClientErrorException.NotFound e) {
                return Optional.empty();
            }
        });
    }

    private static <T> T call(Supplier<T> request) {
        try {
            return request.get();
        } catch (HttpClientErrorException e) {
            throw e;   // un 4xx es una respuesta clara: el proveedor no cobró
        } catch (RestClientException e) {
            // Timeout, conexión cortada, 5xx o respuesta ilegible: puede que haya cobrado y puede que no
            throw new ProviderNoResponseException("payment-provider did not answer", e);
        }
    }
}
````

### `payment-service/src/main/java/academy/digitallab/onlinestore/payment/infrastructure/adapter/out/client/ProviderHttpClient.java`

````java
package academy.digitallab.onlinestore.payment.infrastructure.adapter.out.client;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.PostExchange;

import java.math.BigDecimal;

/** HTTP Interface del proveedor de pagos. */
public interface ProviderHttpClient {

    record ChargeRequest(String reference, BigDecimal amount) {
    }

    record ChargeResponse(String id) {
    }

    /** Si {@code key} es null, la cabecera no se envía. */
    @PostExchange("/charges")
    ChargeResponse charge(@RequestHeader(name = "Idempotency-Key", required = false) String key,
                          @RequestBody ChargeRequest request);

    @GetExchange("/charges/by-key/{key}")
    ChargeResponse findByKey(@PathVariable String key);
}
````

### `payment-service/src/main/java/academy/digitallab/onlinestore/payment/infrastructure/adapter/out/persistence/PaymentEntity.java`

````java
package academy.digitallab.onlinestore.payment.infrastructure.adapter.out.persistence;

import academy.digitallab.onlinestore.payment.domain.model.Payment;
import academy.digitallab.onlinestore.payment.domain.model.PaymentStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "tbl_payments")
public class PaymentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "invoice_id")
    private Long invoiceId;

    private BigDecimal amount;

    @Column(name = "idempotency_key")
    private String idempotencyKey;

    @Enumerated(EnumType.STRING)
    private PaymentStatus status;

    @Column(name = "charge_id")
    private String chargeId;

    @Column(name = "created_at")
    private Instant createdAt;

    protected PaymentEntity() {
    }

    static PaymentEntity from(Payment p) {
        PaymentEntity e = new PaymentEntity();
        e.id = p.id();
        e.invoiceId = p.invoiceId();
        e.amount = p.amount();
        e.idempotencyKey = p.idempotencyKey();
        e.status = p.status();
        e.chargeId = p.chargeId();
        e.createdAt = p.createdAt();
        return e;
    }

    Payment toDomain() {
        return new Payment(id, invoiceId, amount, idempotencyKey, status, chargeId, createdAt);
    }
}
````

### `payment-service/src/main/java/academy/digitallab/onlinestore/payment/infrastructure/adapter/out/persistence/PaymentJpaRepository.java`

````java
package academy.digitallab.onlinestore.payment.infrastructure.adapter.out.persistence;

import academy.digitallab.onlinestore.payment.domain.model.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface PaymentJpaRepository extends JpaRepository<PaymentEntity, Long> {

    Optional<PaymentEntity> findByInvoiceId(Long invoiceId);

    List<PaymentEntity> findTop100ByStatusInAndCreatedAtBeforeOrderByIdAsc(Collection<PaymentStatus> statuses, Instant limit);
}
````

### `payment-service/src/main/java/academy/digitallab/onlinestore/payment/infrastructure/adapter/out/persistence/PaymentPersistenceAdapter.java`

````java
package academy.digitallab.onlinestore.payment.infrastructure.adapter.out.persistence;

import academy.digitallab.onlinestore.payment.domain.model.Payment;
import academy.digitallab.onlinestore.payment.domain.model.PaymentStatus;
import academy.digitallab.onlinestore.payment.domain.port.out.PaymentRepositoryPort;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Component
public class PaymentPersistenceAdapter implements PaymentRepositoryPort {

    private final PaymentJpaRepository repository;

    public PaymentPersistenceAdapter(PaymentJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<Payment> insert(Payment payment) {
        try {
            return Optional.of(repository.saveAndFlush(PaymentEntity.from(payment)).toDomain());
        } catch (DataIntegrityViolationException e) {
            // Otra petición guardó antes el pago de esta factura. Cualquier otra violación sí es un error.
            if (repository.findByInvoiceId(payment.invoiceId()).isEmpty()) {
                throw e;
            }
            return Optional.empty();
        }
    }

    @Override
    public Payment update(Payment payment) {
        return repository.save(PaymentEntity.from(payment)).toDomain();
    }

    @Override
    public Optional<Payment> findById(Long id) {
        return repository.findById(id).map(PaymentEntity::toDomain);
    }

    @Override
    public Optional<Payment> findByInvoiceId(Long invoiceId) {
        return repository.findByInvoiceId(invoiceId).map(PaymentEntity::toDomain);
    }

    @Override
    public List<Payment> findUnresolvedBefore(Instant limit) {
        return repository.findTop100ByStatusInAndCreatedAtBeforeOrderByIdAsc(
                        List.of(PaymentStatus.PENDING, PaymentStatus.UNKNOWN), limit)
                .stream().map(PaymentEntity::toDomain).toList();
    }
}
````

### `payment-service/src/main/java/academy/digitallab/onlinestore/payment/infrastructure/config/BearerTokenRelayInterceptor.java`

````java
package academy.digitallab.onlinestore.payment.infrastructure.config;

import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.io.IOException;

/** Propaga el JWT de la petición entrante a shopping-service. Al proveedor externo no se le envía. */
public class BearerTokenRelayInterceptor implements ClientHttpRequestInterceptor {

    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution)
            throws IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof JwtAuthenticationToken jwt) {
            request.getHeaders().setBearerAuth(jwt.getToken().getTokenValue());
        }
        return execution.execute(request, body);
    }
}
````

### `payment-service/src/main/java/academy/digitallab/onlinestore/payment/infrastructure/config/HttpClientConfig.java`

````java
package academy.digitallab.onlinestore.payment.infrastructure.config;

import academy.digitallab.onlinestore.payment.infrastructure.adapter.out.client.InvoiceHttpClient;
import academy.digitallab.onlinestore.payment.infrastructure.adapter.out.client.ProviderHttpClient;
import io.micrometer.observation.ObservationRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

import java.time.Duration;

/** HTTP Interfaces con RestClient, timeouts y tracing. */
@Configuration
public class HttpClientConfig {

    @Bean
    InvoiceHttpClient invoiceHttpClient(@Value("${clients.shopping.url}") String url,
                                        @Value("${clients.shopping.read-timeout}") Duration readTimeout,
                                        ObservationRegistry registry) {
        RestClient client = builder(url, readTimeout, registry)
                .requestInterceptor(new BearerTokenRelayInterceptor())
                .build();
        return proxy(client, InvoiceHttpClient.class);
    }

    @Bean
    ProviderHttpClient providerHttpClient(@Value("${clients.provider.url}") String url,
                                          @Value("${clients.provider.read-timeout}") Duration readTimeout,
                                          ObservationRegistry registry) {
        return proxy(builder(url, readTimeout, registry).build(), ProviderHttpClient.class);
    }

    private static RestClient.Builder builder(String url, Duration readTimeout, ObservationRegistry registry) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(2));
        requestFactory.setReadTimeout(readTimeout);
        return RestClient.builder().baseUrl(url).requestFactory(requestFactory).observationRegistry(registry);
    }

    private static <T> T proxy(RestClient client, Class<T> type) {
        return HttpServiceProxyFactory.builderFor(RestClientAdapter.create(client)).build().createClient(type);
    }
}
````

### `payment-service/src/main/java/academy/digitallab/onlinestore/payment/infrastructure/config/PaymentConfig.java`

````java
package academy.digitallab.onlinestore.payment.infrastructure.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.resilience.annotation.EnableResilientMethods;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Activa {@code @Retryable} y la tarea de reconciliación. */
@Configuration
@EnableResilientMethods
@EnableScheduling
public class PaymentConfig {
}
````

### `payment-service/src/main/java/academy/digitallab/onlinestore/payment/infrastructure/config/SecurityConfig.java`

````java
package academy.digitallab.onlinestore.payment.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Ep. 11 — payment-service como OAuth2 Resource Server (validación de JWT vía JWKS).
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))  // la consola H2 usa frames
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/actuator/**").permitAll()  // dev: métricas/health públicas para Prometheus
                        .requestMatchers("/h2-console/**").permitAll()  // solo existe en el perfil local
                        .anyRequest().authenticated())
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()));
        return http.build();
    }
}
````

### `payment-service/src/main/resources/application.yml`

````yaml
spring:
  application:
    name: payment-service
  threads:
    virtual:
      enabled: true
  profiles:
    active: local
  # Ep. 11: Resource Server — validación de JWT por JWKS del Authorization Server
  security:
    oauth2:
      resourceserver:
        jwt:
          jwk-set-uri: ${AUTH_JWK_SET_URI:http://localhost:9000/oauth2/jwks}
  jpa:
    hibernate:
      ddl-auto: none
    open-in-view: false
    show-sql: false
  sql:
    init:
      mode: always

server:
  port: 8094

app:
  # Ponlo a false para ver el cobro duplicado: los reintentos dejan de enviar la clave
  idempotency:
    enabled: ${APP_IDEMPOTENCY_ENABLED:true}
  reconciliation:
    delay: 5s
    # Mayor que lo que puede durar un cobro con sus reintentos, para no tocar los que siguen en curso
    min-age: 30s

clients:
  shopping:
    url: ${CLIENTS_SHOPPING_URL:http://localhost:8093}
    read-timeout: 10s
  provider:
    url: ${CLIENTS_PROVIDER_URL:http://localhost:8096}
    read-timeout: 2s

management:
  tracing:
    sampling:
      probability: 1.0
  opentelemetry:
    tracing:
      export:
        otlp:
          # OTEL_EXPORTER_OTLP_ENDPOINT es la URL base del colector (estándar de OpenTelemetry)
          endpoint: ${OTEL_EXPORTER_OTLP_ENDPOINT:http://localhost:4318}/v1/traces
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
  endpoint:
    health:
      probes:
        enabled: true

---
spring:
  config:
    activate:
      on-profile: local
  datasource:
    url: jdbc:h2:mem:paymentdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
    driver-class-name: org.h2.Driver
    username: sa
    password:
  h2:
    console:
      enabled: true

---
spring:
  config:
    activate:
      on-profile: postgres
  datasource:
    url: ${SPRING_DATASOURCE_URL:jdbc:postgresql://localhost:5432/paymentdb}
    username: ${SPRING_DATASOURCE_USERNAME:store}
    password: ${SPRING_DATASOURCE_PASSWORD:store}
    driver-class-name: org.postgresql.Driver
````

### `payment-service/src/main/resources/schema.sql`

````sql
-- Esquema portable H2 / PostgreSQL
CREATE TABLE IF NOT EXISTS tbl_payments (
    id              BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    invoice_id      BIGINT         NOT NULL UNIQUE,   -- una factura, un pago
    amount          NUMERIC(12, 2) NOT NULL,
    idempotency_key VARCHAR(64)    NOT NULL UNIQUE,
    status          VARCHAR(20)    NOT NULL,
    charge_id       VARCHAR(64),
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL
);
````

### `payment-service/src/test/java/academy/digitallab/onlinestore/payment/AbstractPaymentTest.java`

````java
package academy.digitallab.onlinestore.payment;

import academy.digitallab.onlinestore.payment.domain.model.Invoice;
import academy.digitallab.onlinestore.payment.domain.port.in.PaymentUseCase;
import academy.digitallab.onlinestore.payment.domain.port.out.InvoiceClientPort;
import academy.digitallab.onlinestore.payment.infrastructure.adapter.out.persistence.PaymentJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.containers.PostgreSQLContainer;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

/** PostgreSQL real, proveedor por HTTP real y shopping-service simulado. La tarea periódica no se ejecuta sola. */
@SpringBootTest(properties = {
        "clients.provider.read-timeout=500ms",
        "app.reconciliation.delay=1h",
        "app.reconciliation.min-age=0s"})
@ActiveProfiles("postgres")
abstract class AbstractPaymentTest {

    @ServiceConnection
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine");
    static final FakeProvider provider = new FakeProvider();

    static {
        postgres.start();   // uno para todas las clases de test; Testcontainers lo elimina al terminar
    }

    @DynamicPropertySource
    static void providerUrl(DynamicPropertyRegistry registry) {
        registry.add("clients.provider.url", provider::url);
    }

    @MockitoBean
    InvoiceClientPort invoiceClient;
    @Autowired
    PaymentUseCase payments;
    @Autowired
    PaymentJpaRepository repository;

    @BeforeEach
    void reset() {
        repository.deleteAll();
        provider.reset();
        givenInvoice("CONFIRMED");
    }

    void givenInvoice(String state) {
        when(invoiceClient.getInvoice(anyLong())).thenAnswer(call -> new Invoice(call.getArgument(0), state,
                List.of(new Invoice.Item(new BigDecimal("2.0"), new BigDecimal("10.25")))));
    }
}
````

### `payment-service/src/test/java/academy/digitallab/onlinestore/payment/DuplicateChargeTest.java`

````java
package academy.digitallab.onlinestore.payment;

import academy.digitallab.onlinestore.payment.domain.model.PaymentStatus;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.TestPropertySource;

import static org.assertj.core.api.Assertions.assertThat;

/** El error que enseña el episodio: sin clave, reintentar tras perder la respuesta cobra dos veces. */
@TestPropertySource(properties = "app.idempotency.enabled=false")
class DuplicateChargeTest extends AbstractPaymentTest {

    @Test
    void retryWithoutKeyChargesTwice() {
        provider.loseNext.set(1);

        assertThat(payments.pay(1L).status()).isEqualTo(PaymentStatus.APPROVED);

        assertThat(provider.keysReceived).containsExactly("null", "null");
        assertThat(provider.charges).hasSize(2);
    }
}
````

### `payment-service/src/test/java/academy/digitallab/onlinestore/payment/FakeProvider.java`

````java
package academy.digitallab.onlinestore.payment;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/** Proveedor de prueba por HTTP real: cobra y, si se le pide, responde después del timeout. */
class FakeProvider {

    /** Identificador de cada cobro hecho, en orden. */
    final List<String> charges = new CopyOnWriteArrayList<>();
    final List<String> keysReceived = new CopyOnWriteArrayList<>();
    final AtomicInteger loseNext = new AtomicInteger();
    private final Map<String, String> byKey = new ConcurrentHashMap<>();
    private final HttpServer server;

    FakeProvider() {
        try {
            server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
        server.createContext("/charges", this::handle);
        server.start();
    }

    String url() {
        return "http://localhost:" + server.getAddress().getPort();
    }

    void reset() {
        charges.clear();
        keysReceived.clear();
        byKey.clear();
        loseNext.set(0);
    }

    private void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        if (path.startsWith("/charges/by-key/")) {
            String id = byKey.get(path.substring("/charges/by-key/".length()));
            respond(exchange, id == null ? 404 : 200, id);
            return;
        }
        exchange.getRequestBody().readAllBytes();
        String key = exchange.getRequestHeaders().getFirst("Idempotency-Key");
        keysReceived.add(String.valueOf(key));
        String id = key == null ? newCharge() : byKey.computeIfAbsent(key, k -> newCharge());
        if (loseNext.getAndUpdate(n -> Math.max(0, n - 1)) > 0) {
            try {
                Thread.sleep(1500);   // el cliente espera 500 ms
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        respond(exchange, 200, id);
    }

    private synchronized String newCharge() {
        String id = "ch_" + (charges.size() + 1);
        charges.add(id);
        return id;
    }

    private static void respond(HttpExchange exchange, int status, String id) throws IOException {
        byte[] body = ("{\"id\":\"" + id + "\"}").getBytes(StandardCharsets.UTF_8);
        try (exchange) {
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(status, body.length);
            exchange.getResponseBody().write(body);
        }
    }
}
````

### `payment-service/src/test/java/academy/digitallab/onlinestore/payment/PaymentIdempotencyTest.java`

````java
package academy.digitallab.onlinestore.payment;

import academy.digitallab.onlinestore.payment.domain.exception.InvoiceNotPayableException;
import academy.digitallab.onlinestore.payment.domain.model.Payment;
import academy.digitallab.onlinestore.payment.domain.model.PaymentStatus;
import org.junit.jupiter.api.Test;

import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** PAY-017 — pase lo que pase con la respuesta, un solo cobro. */
class PaymentIdempotencyTest extends AbstractPaymentTest {

    @Test
    void lostResponseIsRetriedWithTheSameKeyAndChargesOnce() {
        provider.loseNext.set(1);

        Payment payment = payments.pay(1L);

        assertThat(payment.status()).isEqualTo(PaymentStatus.APPROVED);
        assertThat(payment.amount()).isEqualByComparingTo("20.50");
        assertThat(provider.keysReceived).containsExactly(payment.idempotencyKey(), payment.idempotencyKey());
        assertThat(provider.charges).containsExactly(payment.chargeId());
    }

    @Test
    void withoutAnyResponseThePaymentIsUnknownUntilReconciled() {
        provider.loseNext.set(3);   // el intento original y los dos reintentos

        Payment payment = payments.pay(1L);
        assertThat(payment.status()).isEqualTo(PaymentStatus.UNKNOWN);

        payments.reconcile();

        Payment resolved = payments.findById(payment.id());
        assertThat(resolved.status()).isEqualTo(PaymentStatus.APPROVED);
        assertThat(provider.charges).containsExactly(resolved.chargeId());
        assertThat(provider.keysReceived).hasSize(3);   // la reconciliación consultó, no volvió a cobrar
    }

    @Test
    void payingTheSameInvoiceTwiceReturnsTheSamePayment() {
        Payment first = payments.pay(1L);
        Payment second = payments.pay(1L);

        assertThat(second.id()).isEqualTo(first.id());
        assertThat(provider.charges).hasSize(1);
    }

    @Test
    void simultaneousRequestsChargeOnce() throws Exception {
        CountDownLatch start = new CountDownLatch(1);
        Callable<Payment> request = () -> {
            start.await();
            return payments.pay(1L);
        };
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            var futures = IntStream.range(0, 8).mapToObj(i -> executor.submit(request)).toList();
            start.countDown();
            for (var future : futures) {
                assertThat(future.get().invoiceId()).isEqualTo(1L);
            }
        }
        assertThat(repository.count()).isEqualTo(1);
        assertThat(provider.charges).hasSize(1);
    }

    @Test
    void onlyConfirmedInvoicesArePaid() {
        givenInvoice("CANCELLED");

        assertThatThrownBy(() -> payments.pay(1L)).isInstanceOf(InvoiceNotPayableException.class);
        assertThat(repository.count()).isZero();
        assertThat(provider.charges).isEmpty();
    }
}
````

## Probar

Primero, el error. Con la clave apagada:

```bash
APP_IDEMPOTENCY_ENABLED=false make up
TOKEN=$(make -s token | python3 -c 'import json,sys; print(json.load(sys.stdin)["access_token"])')

# Una factura nueva; la saga la confirma en un par de segundos
curl -s -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' localhost:8000/invoices \
  -d '{"numberInvoice":"P-1","customerId":1,"items":[{"productId":1,"quantity":1,"price":10}]}'
ID=100                                              # el id de la respuesta anterior

curl -X POST "localhost:8096/simulator/lose-responses?times=1"
curl -s -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  localhost:8000/payments -d "{\"invoiceId\":$ID}"
curl -s "localhost:8096/charges?reference=invoice-$ID"   # dos cobros para una sola factura
```

El pago sale `APPROVED` y nadie se entera del cobro de más. Ahora, con la clave:

```bash
make up                                             # vuelve a crear payment-service con la clave activa
```

Repite los pasos con otra factura: un solo cobro. Para ver `UNKNOWN`, pierde también los reintentos con `times=3`:

```bash
curl -s -H "Authorization: Bearer $TOKEN" localhost:8000/payments/<id-del-pago>
```

El pago responde `202` y `UNKNOWN`. Unos 30 segundos después, la reconciliación encuentra el cobro por su clave y pasa a
`APPROVED`, sin cobrar otra vez.

| Situación | Respuesta | Cobros |
| --- | --- | ---: |
| Se pierde una respuesta, sin clave | `200 APPROVED` | 2 |
| Se pierde una respuesta, con clave | `200 APPROVED` | 1 |
| Se pierden las tres respuestas | `202 UNKNOWN` y luego `APPROVED` | 1 |
| El proveedor está caído | `202 UNKNOWN` y luego `APPROVED` | 1 |
| Se paga dos veces la misma factura | El mismo pago | 1 |
| La factura no está `CONFIRMED` | `409` | 0 |

Los tests pasan de 17 a 26. `DuplicateChargeTest` reproduce el error y `PaymentIdempotencyTest` comprueba la solución.

Límite de la demo: los cobros del proveedor están en memoria y se pierden al reiniciarlo.
