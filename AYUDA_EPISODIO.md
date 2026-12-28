# T2 · 7 — Kafka, Saga y Outbox

- Rama base: `t2_episodio_07_base`
- Rama final: `t2_episodio_07_final`

## Objetivo

Resolver la inconsistencia de la temporada. La factura nace en `PENDING` y su evento se guarda en `outbox_event` dentro de
la misma transacción. Un proceso lo publica en Kafka, Product descuenta el stock y responde, y Shopping confirma o cancela
la factura. El descuento síncrono por HTTP desaparece.

> Los comentarios `Ep. N` del código usan la numeración original del curso, que no coincide con la de los videos.

## Cómo usar

```bash
git checkout t2_episodio_07_base                    # el proyecto al empezar el video
git diff t2_episodio_07_base..t2_episodio_07_final                # todo lo que cambia
git checkout t2_episodio_07_final                   # el proyecto al terminar
```

## Archivos

| Estado | Archivo | Añadidas | Quitadas |
| --- | --- | ---: | ---: |
| modificado | `docker-compose.yml` | 26 | 0 |
| modificado | `product-service/pom.xml` | 16 | 0 |
| nuevo | `product-service/src/main/java/academy/digitallab/onlinestore/product/domain/model/StockItem.java` | 7 | 0 |
| modificado | `product-service/src/main/java/academy/digitallab/onlinestore/product/domain/port/in/ProductUseCase.java` | 4 | 0 |
| modificado | `product-service/src/main/java/academy/digitallab/onlinestore/product/domain/service/ProductService.java` | 8 | 0 |
| nuevo | `product-service/src/main/java/academy/digitallab/onlinestore/product/infrastructure/messaging/InvoiceCreatedListener.java` | 59 | 0 |
| nuevo | `product-service/src/main/java/academy/digitallab/onlinestore/product/infrastructure/messaging/SagaEvents.java` | 21 | 0 |
| modificado | `product-service/src/main/resources/application.yml` | 19 | 0 |
| nuevo | `product-service/src/test/java/academy/digitallab/onlinestore/product/ProductSagaKafkaTest.java` | 98 | 0 |
| modificado | `shopping-service/pom.xml` | 16 | 0 |
| nuevo | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/domain/event/InvoiceCreatedEvent.java` | 13 | 0 |
| nuevo | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/domain/event/StockProcessedEvent.java` | 8 | 0 |
| modificado | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/domain/port/in/InvoiceUseCase.java` | 3 | 0 |
| nuevo | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/domain/port/out/OutboxPort.java` | 10 | 0 |
| modificado | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/domain/service/InvoiceService.java` | 29 | 11 |
| nuevo | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/adapter/out/persistence/OutboxJpaRepository.java` | 11 | 0 |
| nuevo | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/adapter/out/persistence/OutboxPersistenceAdapter.java` | 29 | 0 |
| nuevo | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/adapter/out/persistence/entity/OutboxEventEntity.java` | 87 | 0 |
| nuevo | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/config/SagaConfig.java` | 15 | 0 |
| nuevo | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/messaging/OutboxRelay.java` | 58 | 0 |
| nuevo | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/messaging/StockProcessedListener.java` | 38 | 0 |
| modificado | `shopping-service/src/main/resources/application.yml` | 20 | 0 |
| modificado | `shopping-service/src/main/resources/schema.sql` | 11 | 0 |
| modificado | `shopping-service/src/test/java/academy/digitallab/onlinestore/shopping/ShoppingServiceIntegrationTest.java` | 16 | 19 |

## Código que se modifica

### `docker-compose.yml`

````diff
@@ -34,6 +34,24 @@ services:
       timeout: 5s
       retries: 10
 
+  # Ep. 12 — Kafka en modo KRaft (nodo único) para la saga + outbox
+  kafka:
+    image: apache/kafka:3.9.0
+    environment:
+      KAFKA_NODE_ID: 1
+      KAFKA_PROCESS_ROLES: broker,controller
+      KAFKA_LISTENERS: PLAINTEXT://:9092,CONTROLLER://:9093
+      KAFKA_ADVERTISED_LISTENERS: PLAINTEXT://kafka:9092
+      KAFKA_CONTROLLER_LISTENER_NAMES: CONTROLLER
+      KAFKA_CONTROLLER_QUORUM_VOTERS: 1@kafka:9093
+      KAFKA_LISTENER_SECURITY_PROTOCOL_MAP: CONTROLLER:PLAINTEXT,PLAINTEXT:PLAINTEXT
+      KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR: 1
+      KAFKA_TRANSACTION_STATE_LOG_REPLICATION_FACTOR: 1
+      KAFKA_TRANSACTION_STATE_LOG_MIN_ISR: 1
+      KAFKA_GROUP_INITIAL_REBALANCE_DELAY_MS: 0
+    ports:
+      - "9092:9092"
+
   product-service:
     build:
       context: .
@@ -44,6 +62,8 @@ services:
       SPRING_DATASOURCE_USERNAME: store
       SPRING_DATASOURCE_PASSWORD: store
       AUTH_JWK_SET_URI: http://auth-server:9000/oauth2/jwks
+      APP_SAGA_ENABLED: "true"
+      SPRING_KAFKA_BOOTSTRAP_SERVERS: kafka:9092
     ports:
       - "8091:8091"
     depends_on:
@@ -51,6 +71,8 @@ services:
         condition: service_healthy
       auth-server:
         condition: service_started
+      kafka:
+        condition: service_started
 
   customer-service:
     build:
@@ -80,6 +102,8 @@ services:
       SPRING_DATASOURCE_USERNAME: store
       SPRING_DATASOURCE_PASSWORD: store
       AUTH_JWK_SET_URI: http://auth-server:9000/oauth2/jwks
+      APP_SAGA_ENABLED: "true"
+      SPRING_KAFKA_BOOTSTRAP_SERVERS: kafka:9092
       # Descubrimiento por DNS de Docker: nombres de servicio como host
       CLIENTS_PRODUCT_URL: http://product-service:8091
       CLIENTS_CUSTOMER_URL: http://customer-service:8092
@@ -90,6 +114,8 @@ services:
         condition: service_healthy
       auth-server:
         condition: service_started
+      kafka:
+        condition: service_started
       product-service:
         condition: service_started
       customer-service:
````

### `product-service/pom.xml`

````diff
@@ -53,6 +53,12 @@
             <artifactId>spring-boot-starter-oauth2-resource-server</artifactId>
         </dependency>
 
+        <!-- Ep. 12: consumidor/productor de eventos de saga (Kafka) -->
+        <dependency>
+            <groupId>org.springframework.boot</groupId>
+            <artifactId>spring-boot-starter-kafka</artifactId>
+        </dependency>
+
         <dependency>
             <groupId>com.h2database</groupId>
             <artifactId>h2</artifactId>
@@ -100,6 +106,16 @@
             <artifactId>testcontainers-postgresql</artifactId>
             <scope>test</scope>
         </dependency>
+        <dependency>
+            <groupId>org.testcontainers</groupId>
+            <artifactId>testcontainers-kafka</artifactId>
+            <scope>test</scope>
+        </dependency>
+        <dependency>
+            <groupId>org.springframework.boot</groupId>
+            <artifactId>spring-boot-starter-kafka-test</artifactId>
+            <scope>test</scope>
+        </dependency>
     </dependencies>
 
     <build>
````

### `product-service/src/main/java/academy/digitallab/onlinestore/product/domain/port/in/ProductUseCase.java`

````diff
@@ -1,6 +1,7 @@
 package academy.digitallab.onlinestore.product.domain.port.in;
 
 import academy.digitallab.onlinestore.product.domain.model.Product;
+import academy.digitallab.onlinestore.product.domain.model.StockItem;
 
 import java.util.List;
 
@@ -23,4 +24,7 @@ public interface ProductUseCase {
     Product delete(Long id);
 
     Product updateStock(Long id, Double quantity);
+
+    /** Descuenta el stock de todos los ítems o de ninguno. */
+    void updateStock(List<StockItem> items);
 }
````

### `product-service/src/main/java/academy/digitallab/onlinestore/product/domain/service/ProductService.java`

````diff
@@ -3,6 +3,7 @@ package academy.digitallab.onlinestore.product.domain.service;
 import academy.digitallab.onlinestore.product.domain.exception.InsufficientStockException;
 import academy.digitallab.onlinestore.product.domain.exception.NotFoundException;
 import academy.digitallab.onlinestore.product.domain.model.Product;
+import academy.digitallab.onlinestore.product.domain.model.StockItem;
 import academy.digitallab.onlinestore.product.domain.port.in.ProductUseCase;
 import academy.digitallab.onlinestore.product.domain.port.out.CategoryRepositoryPort;
 import academy.digitallab.onlinestore.product.domain.port.out.ProductRepositoryPort;
@@ -102,4 +103,11 @@ public class ProductService implements ProductUseCase {
         }
         return productRepository.save(current.withStock(newStock));
     }
+
+    @Override
+    @Transactional
+    public void updateStock(List<StockItem> items) {
+        // Una sola transacción: si un ítem falla, se deshacen los descuentos anteriores.
+        items.forEach(item -> updateStock(item.productId(), item.quantity()));
+    }
 }
````

### `product-service/src/main/resources/application.yml`

````diff
@@ -22,10 +22,29 @@ spring:
   sql:
     init:
       mode: always
+  # Ep. 12 — Kafka (participante de la saga)
+  kafka:
+    bootstrap-servers: ${SPRING_KAFKA_BOOTSTRAP_SERVERS:localhost:9092}
+    consumer:
+      group-id: product-saga
+      auto-offset-reset: earliest
+      key-deserializer: org.apache.kafka.common.serialization.StringDeserializer
+      value-deserializer: org.apache.kafka.common.serialization.StringDeserializer
+    producer:
+      key-serializer: org.apache.kafka.common.serialization.StringSerializer
+      value-serializer: org.apache.kafka.common.serialization.StringSerializer
 
 server:
   port: 8091
 
+# Ep. 12 — saga desactivada por defecto (se activa en Docker y en el test de Kafka)
+app:
+  saga:
+    enabled: ${APP_SAGA_ENABLED:false}
+    topics:
+      invoice-created: invoice-created
+      stock-processed: stock-processed
+
 management:
   # Ep. 10: tracing distribuido
   tracing:
````

### `shopping-service/pom.xml`

````diff
@@ -63,6 +63,12 @@
             <artifactId>aspectjweaver</artifactId>
         </dependency>
 
+        <!-- Ep. 12: Saga + Outbox con Kafka -->
+        <dependency>
+            <groupId>org.springframework.boot</groupId>
+            <artifactId>spring-boot-starter-kafka</artifactId>
+        </dependency>
+
         <dependency>
             <groupId>com.h2database</groupId>
             <artifactId>h2</artifactId>
@@ -100,6 +106,16 @@
             <artifactId>testcontainers-postgresql</artifactId>
             <scope>test</scope>
         </dependency>
+        <dependency>
+            <groupId>org.testcontainers</groupId>
+            <artifactId>testcontainers-kafka</artifactId>
+            <scope>test</scope>
+        </dependency>
+        <dependency>
+            <groupId>org.springframework.boot</groupId>
+            <artifactId>spring-boot-starter-kafka-test</artifactId>
+            <scope>test</scope>
+        </dependency>
     </dependencies>
 
     <build>
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/domain/port/in/InvoiceUseCase.java`

````diff
@@ -18,4 +18,7 @@ public interface InvoiceUseCase {
     Invoice update(Long id, Invoice invoice);
 
     Invoice delete(Long id);
+
+    /** Ep. 12: actualiza el estado de la factura según el resultado de la saga. */
+    Invoice updateState(Long id, String state);
 }
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/domain/service/InvoiceService.java`

````diff
@@ -1,5 +1,6 @@
 package academy.digitallab.onlinestore.shopping.domain.service;
 
+import academy.digitallab.onlinestore.shopping.domain.event.InvoiceCreatedEvent;
 import academy.digitallab.onlinestore.shopping.domain.exception.NotFoundException;
 import academy.digitallab.onlinestore.shopping.domain.model.Customer;
 import academy.digitallab.onlinestore.shopping.domain.model.Invoice;
@@ -7,6 +8,7 @@ import academy.digitallab.onlinestore.shopping.domain.model.InvoiceItem;
 import academy.digitallab.onlinestore.shopping.domain.port.in.InvoiceUseCase;
 import academy.digitallab.onlinestore.shopping.domain.port.out.CustomerClientPort;
 import academy.digitallab.onlinestore.shopping.domain.port.out.InvoiceRepositoryPort;
+import academy.digitallab.onlinestore.shopping.domain.port.out.OutboxPort;
 import academy.digitallab.onlinestore.shopping.domain.port.out.ProductClientPort;
 import org.springframework.stereotype.Service;
 import org.springframework.transaction.annotation.Transactional;
@@ -23,13 +25,16 @@ public class InvoiceService implements InvoiceUseCase {
     private final InvoiceRepositoryPort invoiceRepository;
     private final ProductClientPort productClient;
     private final CustomerClientPort customerClient;
+    private final OutboxPort outboxPort;
 
     public InvoiceService(InvoiceRepositoryPort invoiceRepository,
                           ProductClientPort productClient,
-                          CustomerClientPort customerClient) {
+                          CustomerClientPort customerClient,
+                          OutboxPort outboxPort) {
         this.invoiceRepository = invoiceRepository;
         this.productClient = productClient;
         this.customerClient = customerClient;
+        this.outboxPort = outboxPort;
     }
 
     @Override
@@ -38,18 +43,23 @@ public class InvoiceService implements InvoiceUseCase {
         return invoiceRepository.findAll();
     }
 
-    /**
-     * Guarda la factura y después descuenta el stock de cada ítem llamando por HTTP a product-service.
-     *
-     * <p>Son dos bases de datos y ninguna transacción las cubre a la vez. No lleva
-     * {@code @Transactional} para no retener una conexión mientras se espera a la red: si el
-     * descuento falla, la factura <b>ya quedó guardada</b> y el stock no se movió. Es la
-     * inconsistencia que más adelante resuelven la saga y el outbox.
-     */
     @Override
+    @Transactional
     public Invoice create(Invoice invoice) {
-        Invoice saved = invoiceRepository.save(invoice.withState("CREATED"));
-        saved.items().forEach(item -> productClient.updateStock(item.productId(), item.quantity()));
+        // Ep. 12 — Saga + Outbox: la factura nace en estado PENDING y, en la MISMA transacción,
+        // se registra el evento en la outbox. Ya no se descuenta stock por HTTP síncrono; un
+        // relay publica el evento a Kafka y product-service descuenta el stock de forma asíncrona.
+        // El resultado (éxito/fallo) vuelve por Kafka y actualiza el estado (CONFIRMED/CANCELLED).
+        Invoice saved = invoiceRepository.save(invoice.withState("PENDING"));
+
+        InvoiceCreatedEvent event = new InvoiceCreatedEvent(
+                saved.id(),
+                saved.customerId(),
+                saved.items().stream()
+                        .map(i -> new InvoiceCreatedEvent.Item(i.productId(), i.quantity()))
+                        .toList());
+        outboxPort.append("INVOICE", saved.id(), "InvoiceCreated", event);
+
         return saved;
     }
 
@@ -96,4 +106,12 @@ public class InvoiceService implements InvoiceUseCase {
                 .orElseThrow(() -> new NotFoundException("Invoice not found: " + id));
         return invoiceRepository.save(current.withState("DELETED"));
     }
+
+    @Override
+    @Transactional
+    public Invoice updateState(Long id, String state) {
+        Invoice current = invoiceRepository.findById(id)
+                .orElseThrow(() -> new NotFoundException("Invoice not found: " + id));
+        return invoiceRepository.save(current.withState(state));
+    }
 }
````

### `shopping-service/src/main/resources/application.yml`

````diff
@@ -20,10 +20,30 @@ spring:
   sql:
     init:
       mode: always
+  # Ep. 12 — Kafka (saga + outbox)
+  kafka:
+    bootstrap-servers: ${SPRING_KAFKA_BOOTSTRAP_SERVERS:localhost:9092}
+    consumer:
+      group-id: shopping-saga
+      auto-offset-reset: earliest
+      key-deserializer: org.apache.kafka.common.serialization.StringDeserializer
+      value-deserializer: org.apache.kafka.common.serialization.StringDeserializer
+    producer:
+      key-serializer: org.apache.kafka.common.serialization.StringSerializer
+      value-serializer: org.apache.kafka.common.serialization.StringSerializer
 
 server:
   port: 8093
 
+# Ep. 12 — saga desactivada por defecto (se activa en Docker y en el test de Kafka)
+app:
+  saga:
+    enabled: ${APP_SAGA_ENABLED:false}
+    relay-delay-ms: 1000
+    topics:
+      invoice-created: invoice-created
+      stock-processed: stock-processed
+
 # URLs de los servicios dependientes. Por defecto localhost; en Docker se sobreescriben
 # con los nombres DNS de los contenedores (ver perfil 'docker'/variables de entorno).
 clients:
````

### `shopping-service/src/main/resources/schema.sql`

````diff
@@ -15,3 +15,14 @@ CREATE TABLE IF NOT EXISTS tbl_invoice_items (
     product_id BIGINT,
     invoice_id BIGINT REFERENCES tbl_invoices (id)
 );
+
+-- Ep. 12 — tabla Outbox: eventos escritos en la misma transacción que la factura.
+CREATE TABLE IF NOT EXISTS outbox_event (
+    id             BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
+    aggregate_type VARCHAR(100),
+    aggregate_id   BIGINT,
+    event_type     VARCHAR(100),
+    payload        VARCHAR(4000),
+    created_at     TIMESTAMP,
+    sent           BOOLEAN DEFAULT FALSE
+);
````

### `shopping-service/src/test/java/academy/digitallab/onlinestore/shopping/ShoppingServiceIntegrationTest.java`

````diff
@@ -7,6 +7,7 @@ import academy.digitallab.onlinestore.shopping.domain.model.Product;
 import academy.digitallab.onlinestore.shopping.domain.port.in.InvoiceUseCase;
 import academy.digitallab.onlinestore.shopping.domain.port.out.CustomerClientPort;
 import academy.digitallab.onlinestore.shopping.domain.port.out.ProductClientPort;
+import academy.digitallab.onlinestore.shopping.infrastructure.adapter.out.persistence.OutboxJpaRepository;
 import org.junit.jupiter.api.Test;
 import org.springframework.beans.factory.annotation.Autowired;
 import org.springframework.boot.test.context.SpringBootTest;
@@ -20,7 +21,6 @@ import org.testcontainers.junit.jupiter.Testcontainers;
 import java.util.List;
 
 import static org.assertj.core.api.Assertions.assertThat;
-import static org.assertj.core.api.Assertions.assertThatThrownBy;
 import static org.mockito.ArgumentMatchers.any;
 import static org.mockito.Mockito.verify;
 import static org.mockito.Mockito.when;
@@ -47,28 +47,25 @@ class ShoppingServiceIntegrationTest {
     @MockitoBean
     CustomerClientPort customerClient;
 
-    @Test
-    void createInvoiceDiscountsStockOfEachItem() {
-        Invoice created = invoiceUseCase.create(newInvoice("0002"));
-
-        assertThat(created.id()).isNotNull();
-        assertThat(created.state()).isEqualTo("CREATED");
-        verify(productClient).updateStock(1L, 3.0);
-    }
+    @Autowired
+    OutboxJpaRepository outboxRepository;
 
-    /** Deja a la vista la inconsistencia: el stock no se descontó, pero la factura existe. */
     @Test
-    void invoiceSurvivesWhenStockDiscountFails() {
-        when(productClient.updateStock(any(), any())).thenThrow(new RuntimeException("connection refused"));
-
-        assertThatThrownBy(() -> invoiceUseCase.create(newInvoice("0003"))).hasMessage("connection refused");
+    void createInvoiceIsPendingAndWritesOutboxEvent() {
+        Invoice invoice = new Invoice(null, "0002", "compra", 1L, null, null,
+                List.of(new InvoiceItem(null, 3.0, 10.0, 1L, null)), null);
 
-        assertThat(invoiceUseCase.findAll()).extracting(Invoice::numberInvoice).contains("0003");
-    }
+        long outboxBefore = outboxRepository.count();
+        Invoice created = invoiceUseCase.create(invoice);
 
-    private static Invoice newInvoice(String number) {
-        return new Invoice(null, number, "compra", 1L, null, null,
-                List.of(new InvoiceItem(null, 3.0, 10.0, 1L, null)), null);
+        // Ep. 12: la factura nace PENDING; el descuento de stock es asíncrono (saga).
+        assertThat(created.id()).isNotNull();
+        assertThat(created.state()).isEqualTo("PENDING");
+        // Se escribió un evento en la outbox en la misma transacción.
+        assertThat(outboxRepository.count()).isEqualTo(outboxBefore + 1);
+        assertThat(outboxRepository.findTop100BySentFalseOrderByIdAsc())
+                .anyMatch(e -> "InvoiceCreated".equals(e.getEventType())
+                        && e.getAggregateId().equals(created.id()));
     }
 
     @Test
````

## Código nuevo

### `product-service/src/main/java/academy/digitallab/onlinestore/product/domain/model/StockItem.java`

````java
package academy.digitallab.onlinestore.product.domain.model;

/**
 * Cantidad a descontar del stock de un producto.
 */
public record StockItem(Long productId, Double quantity) {
}
````

### `product-service/src/main/java/academy/digitallab/onlinestore/product/infrastructure/messaging/InvoiceCreatedListener.java`

````java
package academy.digitallab.onlinestore.product.infrastructure.messaging;

import academy.digitallab.onlinestore.product.domain.model.StockItem;
import academy.digitallab.onlinestore.product.domain.port.in.ProductUseCase;
import academy.digitallab.onlinestore.product.infrastructure.messaging.SagaEvents.InvoiceCreatedEvent;
import academy.digitallab.onlinestore.product.infrastructure.messaging.SagaEvents.StockProcessedEvent;
import tools.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Ep. 12 — participante de la saga en product-service: al recibir InvoiceCreated descuenta
 * el stock de todos los ítems, o de ninguno si alguno falla, y publica el resultado
 * (StockProcessed) para que shopping confirme o compense la factura.
 */
@Component
@ConditionalOnProperty(prefix = "app.saga", name = "enabled", havingValue = "true")
public class InvoiceCreatedListener {

    private static final Logger log = LoggerFactory.getLogger(InvoiceCreatedListener.class);

    private final ProductUseCase productUseCase;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final String stockProcessedTopic;

    public InvoiceCreatedListener(ProductUseCase productUseCase,
                                  KafkaTemplate<String, String> kafkaTemplate,
                                  ObjectMapper objectMapper,
                                  @Value("${app.saga.topics.stock-processed}") String stockProcessedTopic) {
        this.productUseCase = productUseCase;
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.stockProcessedTopic = stockProcessedTopic;
    }

    @KafkaListener(topics = "${app.saga.topics.invoice-created}", groupId = "product-saga")
    public void onInvoiceCreated(String message) {
        InvoiceCreatedEvent event = objectMapper.readValue(message, InvoiceCreatedEvent.class);
        StockProcessedEvent result;
        try {
            productUseCase.updateStock(event.items().stream()
                    .map(item -> new StockItem(item.productId(), item.quantity()))
                    .toList());
            result = new StockProcessedEvent(event.invoiceId(), true, null);
            log.info("Saga: stock descontado para factura {}", event.invoiceId());
        } catch (Exception ex) {
            result = new StockProcessedEvent(event.invoiceId(), false, ex.getMessage());
            log.warn("Saga: fallo al descontar stock para factura {}: {}", event.invoiceId(), ex.toString());
        }
        kafkaTemplate.send(stockProcessedTopic, String.valueOf(event.invoiceId()),
                objectMapper.writeValueAsString(result));
    }
}
````

### `product-service/src/main/java/academy/digitallab/onlinestore/product/infrastructure/messaging/SagaEvents.java`

````java
package academy.digitallab.onlinestore.product.infrastructure.messaging;

import java.util.List;

/**
 * Contratos de eventos de la saga (ep. 12) vistos desde product-service.
 * Se (de)serializan como JSON; no hay módulo compartido entre servicios a propósito.
 */
public final class SagaEvents {

    private SagaEvents() {
    }

    public record InvoiceCreatedEvent(Long invoiceId, Long customerId, List<Item> items) {
        public record Item(Long productId, Double quantity) {
        }
    }

    public record StockProcessedEvent(Long invoiceId, boolean success, String reason) {
    }
}
````

### `product-service/src/test/java/academy/digitallab/onlinestore/product/ProductSagaKafkaTest.java`

````java
package academy.digitallab.onlinestore.product;

import academy.digitallab.onlinestore.product.domain.port.in.ProductUseCase;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.ConfluentKafkaContainer;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

/**
 * Ep. 12 — verifica el participante de la saga: al publicar InvoiceCreated en Kafka,
 * product-service descuenta el stock del producto. Usa PostgreSQL y Kafka reales (Testcontainers)
 * y activa la saga con app.saga.enabled=true.
 */
@SpringBootTest
@ActiveProfiles("postgres")
@Testcontainers
@TestPropertySource(properties = "app.saga.enabled=true")
class ProductSagaKafkaTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine");

    @Container
    static ConfluentKafkaContainer kafka = new ConfluentKafkaContainer("confluentinc/cp-kafka:7.8.1");

    @DynamicPropertySource
    static void kafkaProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.kafka.bootstrap-servers", kafka::getBootstrapServers);
    }

    @Autowired
    ProductUseCase productUseCase;

    @Autowired
    KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    ObjectMapper objectMapper;

    @Test
    void consumesInvoiceCreatedAndDecrementsStock() throws Exception {
        double stockBefore = productUseCase.findById(1L).stock();

        Map<String, Object> event = Map.of(
                "invoiceId", 1,
                "customerId", 1,
                "items", List.of(Map.of("productId", 1, "quantity", 2.0)));
        kafkaTemplate.send("invoice-created", "1", objectMapper.writeValueAsString(event));

        await().atMost(Duration.ofSeconds(30)).untilAsserted(() ->
                assertThat(productUseCase.findById(1L).stock()).isEqualTo(stockBefore - 2.0));
    }

    @Test
    void failedInvoiceDoesNotDiscountAnyItem() throws Exception {
        double firstBefore = productUseCase.findById(1L).stock();
        double secondBefore = productUseCase.findById(2L).stock();
        double thirdBefore = productUseCase.findById(3L).stock();

        // El primer ítem tiene stock; el segundo, no.
        Map<String, Object> failing = Map.of(
                "invoiceId", 2,
                "customerId", 1,
                "items", List.of(
                        Map.of("productId", 1, "quantity", 1.0),
                        Map.of("productId", 2, "quantity", 9999.0)));
        // Misma clave => misma partición: cuando este se procesa, el anterior ya terminó.
        Map<String, Object> valid = Map.of(
                "invoiceId", 3,
                "customerId", 1,
                "items", List.of(Map.of("productId", 3, "quantity", 1.0)));
        kafkaTemplate.send("invoice-created", "2", objectMapper.writeValueAsString(failing));
        kafkaTemplate.send("invoice-created", "2", objectMapper.writeValueAsString(valid));

        await().atMost(Duration.ofSeconds(30)).untilAsserted(() ->
                assertThat(productUseCase.findById(3L).stock()).isEqualTo(thirdBefore - 1.0));
        assertThat(productUseCase.findById(1L).stock()).isEqualTo(firstBefore);
        assertThat(productUseCase.findById(2L).stock()).isEqualTo(secondBefore);
    }
}
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/domain/event/InvoiceCreatedEvent.java`

````java
package academy.digitallab.onlinestore.shopping.domain.event;

import java.util.List;

/**
 * Evento de dominio publicado cuando se crea una factura (ep. 12). Dispara la saga que
 * descuenta stock en product-service.
 */
public record InvoiceCreatedEvent(Long invoiceId, Long customerId, List<Item> items) {

    public record Item(Long productId, Double quantity) {
    }
}
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/domain/event/StockProcessedEvent.java`

````java
package academy.digitallab.onlinestore.shopping.domain.event;

/**
 * Resultado del procesamiento de stock en product-service (ep. 12). Cierra la saga:
 * éxito → factura CONFIRMED; fallo → compensación → factura CANCELLED.
 */
public record StockProcessedEvent(Long invoiceId, boolean success, String reason) {
}
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/domain/port/out/OutboxPort.java`

````java
package academy.digitallab.onlinestore.shopping.domain.port.out;

/**
 * Puerto de salida del patrón Outbox (ep. 12): registra un evento en la misma transacción
 * local que la escritura de negocio, garantizando atomicidad. Un relay lo publica luego a Kafka.
 */
public interface OutboxPort {

    void append(String aggregateType, Long aggregateId, String eventType, Object payload);
}
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/adapter/out/persistence/OutboxJpaRepository.java`

````java
package academy.digitallab.onlinestore.shopping.infrastructure.adapter.out.persistence;

import academy.digitallab.onlinestore.shopping.infrastructure.adapter.out.persistence.entity.OutboxEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OutboxJpaRepository extends JpaRepository<OutboxEventEntity, Long> {

    List<OutboxEventEntity> findTop100BySentFalseOrderByIdAsc();
}
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/adapter/out/persistence/OutboxPersistenceAdapter.java`

````java
package academy.digitallab.onlinestore.shopping.infrastructure.adapter.out.persistence;

import academy.digitallab.onlinestore.shopping.domain.port.out.OutboxPort;
import academy.digitallab.onlinestore.shopping.infrastructure.adapter.out.persistence.entity.OutboxEventEntity;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

/**
 * Adaptador del puerto Outbox: serializa el evento a JSON y lo persiste. Participa en la
 * transacción del caso de uso que lo invoca (no abre una nueva).
 */
@Component
public class OutboxPersistenceAdapter implements OutboxPort {

    private final OutboxJpaRepository repository;
    private final ObjectMapper objectMapper;

    public OutboxPersistenceAdapter(OutboxJpaRepository repository, ObjectMapper objectMapper) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    @Override
    public void append(String aggregateType, Long aggregateId, String eventType, Object payload) {
        // Jackson 3: writeValueAsString ya no lanza excepción chequeada.
        String json = objectMapper.writeValueAsString(payload);
        repository.save(new OutboxEventEntity(aggregateType, aggregateId, eventType, json));
    }
}
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/adapter/out/persistence/entity/OutboxEventEntity.java`

````java
package academy.digitallab.onlinestore.shopping.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * Fila de la tabla Outbox. Se escribe en la misma transacción que la factura; un relay
 * la publica a Kafka y marca {@code sent = true}.
 */
@Entity
@Table(name = "outbox_event")
public class OutboxEventEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "aggregate_type")
    private String aggregateType;

    @Column(name = "aggregate_id")
    private Long aggregateId;

    @Column(name = "event_type")
    private String eventType;

    @Column(length = 4000)
    private String payload;

    @Column(name = "created_at")
    private Instant createdAt;

    private boolean sent;

    public OutboxEventEntity() {
    }

    public OutboxEventEntity(String aggregateType, Long aggregateId, String eventType, String payload) {
        this.aggregateType = aggregateType;
        this.aggregateId = aggregateId;
        this.eventType = eventType;
        this.payload = payload;
        this.sent = false;
    }

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }

    public Long getId() {
        return id;
    }

    public String getAggregateType() {
        return aggregateType;
    }

    public Long getAggregateId() {
        return aggregateId;
    }

    public String getEventType() {
        return eventType;
    }

    public String getPayload() {
        return payload;
    }

    public boolean isSent() {
        return sent;
    }

    public void setSent(boolean sent) {
        this.sent = sent;
    }
}
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/config/SagaConfig.java`

````java
package academy.digitallab.onlinestore.shopping.infrastructure.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Ep. 12 — habilita la mensajería de la saga (relay de outbox y listeners) solo cuando
 * {@code app.saga.enabled=true}. Así los tests que no necesitan Kafka arrancan sin él.
 */
@Configuration
@EnableScheduling
@ConditionalOnProperty(prefix = "app.saga", name = "enabled", havingValue = "true")
public class SagaConfig {
}
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/messaging/OutboxRelay.java`

````java
package academy.digitallab.onlinestore.shopping.infrastructure.messaging;

import academy.digitallab.onlinestore.shopping.infrastructure.adapter.out.persistence.OutboxJpaRepository;
import academy.digitallab.onlinestore.shopping.infrastructure.adapter.out.persistence.entity.OutboxEventEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Ep. 12 — Relay del Outbox: sondea periódicamente los eventos no enviados y los publica en
 * Kafka, marcándolos como enviados. Desacopla la escritura transaccional de la publicación.
 */
@Component
@ConditionalOnProperty(prefix = "app.saga", name = "enabled", havingValue = "true")
public class OutboxRelay {

    private static final Logger log = LoggerFactory.getLogger(OutboxRelay.class);

    private final OutboxJpaRepository repository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final String invoiceCreatedTopic;

    public OutboxRelay(OutboxJpaRepository repository,
                       KafkaTemplate<String, String> kafkaTemplate,
                       @Value("${app.saga.topics.invoice-created}") String invoiceCreatedTopic) {
        this.repository = repository;
        this.kafkaTemplate = kafkaTemplate;
        this.invoiceCreatedTopic = invoiceCreatedTopic;
    }

    @Scheduled(fixedDelayString = "${app.saga.relay-delay-ms:1000}")
    @Transactional
    public void publishPending() {
        List<OutboxEventEntity> pending = repository.findTop100BySentFalseOrderByIdAsc();
        for (OutboxEventEntity event : pending) {
            try {
                kafkaTemplate.send(invoiceCreatedTopic, String.valueOf(event.getAggregateId()), event.getPayload())
                        .get();
                event.setSent(true);
                log.debug("Outbox event {} publicado en {}", event.getId(), invoiceCreatedTopic);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                log.warn("No se pudo publicar el evento outbox {}: {}", event.getId(), e.toString());
                break; // se reintenta en el próximo ciclo
            }
        }
        repository.saveAll(pending);
    }
}
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/messaging/StockProcessedListener.java`

````java
package academy.digitallab.onlinestore.shopping.infrastructure.messaging;

import academy.digitallab.onlinestore.shopping.domain.event.StockProcessedEvent;
import academy.digitallab.onlinestore.shopping.domain.port.in.InvoiceUseCase;
import tools.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Ep. 12 — cierra la saga: consume el resultado del descuento de stock y actualiza la factura
 * (CONFIRMED en éxito, CANCELLED como compensación en fallo).
 */
@Component
@ConditionalOnProperty(prefix = "app.saga", name = "enabled", havingValue = "true")
public class StockProcessedListener {

    private static final Logger log = LoggerFactory.getLogger(StockProcessedListener.class);

    private final InvoiceUseCase invoiceUseCase;
    private final ObjectMapper objectMapper;

    public StockProcessedListener(InvoiceUseCase invoiceUseCase, ObjectMapper objectMapper) {
        this.invoiceUseCase = invoiceUseCase;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "${app.saga.topics.stock-processed}", groupId = "shopping-saga")
    public void onStockProcessed(String message) {
        StockProcessedEvent event = objectMapper.readValue(message, StockProcessedEvent.class);
        String newState = event.success() ? "CONFIRMED" : "CANCELLED";
        invoiceUseCase.updateState(event.invoiceId(), newState);
        log.info("Saga: factura {} -> {} ({})", event.invoiceId(), newState,
                event.success() ? "stock ok" : event.reason());
    }
}
````

## Probar

```bash
docker compose -f docker-compose.yml -f docker-compose.kong.yml -f docker-compose.observability.yml up --build -d
TOKEN=$(curl -s -u store-client:store-secret -d grant_type=client_credentials \
  http://localhost:9000/oauth2/token | sed 's/.*"access_token":"\([^"]*\)".*/\1/')
curl -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{"numberInvoice":"0002","description":"compra","customerId":1,"items":[{"productId":1,"quantity":1,"price":178.89}]}' \
  http://localhost:8000/invoices
sleep 3
curl -H "Authorization: Bearer $TOKEN" http://localhost:8000/invoices
docker compose -f docker-compose.yml -f docker-compose.kong.yml -f docker-compose.observability.yml down -v
```

Resultado esperado: la factura responde `PENDING` y a los pocos segundos aparece `CONFIRMED`. Si repites la compra con
`"quantity":99999`, termina en `CANCELLED`. Los tests quedan en 12.
