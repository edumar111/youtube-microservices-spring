# T2 · 1 — Adiós Feign, adiós Eureka

- Rama base: `t2_episodio_01_base`
- Rama final: `t2_episodio_01_final`

## Objetivo

Conectar Shopping con Product y Customer usando `RestClient` y HTTP Interfaces de Spring 7, y encontrarlos por el DNS de
Docker. La factura se enriquece con el cliente y los productos, y al crearla se descuenta el stock por HTTP.

La inconsistencia queda a la vista: primero se guarda la factura y después se descuenta el stock. Si Product no responde,
la factura ya existe y el stock no se movió.

También se retira la demo de virtual threads del episodio anterior.

> Los comentarios `Ep. N` del código usan la numeración original del curso, que no coincide con la de los videos.

## Cómo usar

```bash
git checkout t2_episodio_01_base                    # el proyecto al empezar el video
git diff t2_episodio_01_base..t2_episodio_01_final                # todo lo que cambia
git checkout t2_episodio_01_final                   # el proyecto al terminar
```

## Archivos

| Estado | Archivo | Añadidas | Quitadas |
| --- | --- | ---: | ---: |
| modificado | `docker-compose.yml` | 7 | 0 |
| eliminado | `product-service/src/main/java/academy/digitallab/onlinestore/product/infrastructure/adapter/in/web/SlowDemoController.java` | 0 | 27 |
| eliminado | `scripts/carga/Carga.java` | 0 | 52 |
| modificado | `shopping-service/pom.xml` | 1 | 1 |
| modificado | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/ShoppingServiceApplication.java` | 2 | 2 |
| nuevo | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/domain/model/Customer.java` | 12 | 0 |
| modificado | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/domain/model/Invoice.java` | 9 | 4 |
| modificado | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/domain/model/InvoiceItem.java` | 7 | 2 |
| nuevo | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/domain/model/Product.java` | 14 | 0 |
| nuevo | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/domain/port/out/CustomerClientPort.java` | 11 | 0 |
| nuevo | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/domain/port/out/ProductClientPort.java` | 14 | 0 |
| modificado | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/domain/service/InvoiceService.java` | 38 | 5 |
| modificado | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/adapter/in/web/WebMapper.java` | 4 | 2 |
| modificado | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/adapter/in/web/dto/InvoiceDtos.java` | 5 | 1 |
| nuevo | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/adapter/out/client/CustomerClientAdapter.java` | 23 | 0 |
| nuevo | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/adapter/out/client/CustomerHttpClient.java` | 16 | 0 |
| nuevo | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/adapter/out/client/ProductClientAdapter.java` | 30 | 0 |
| nuevo | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/adapter/out/client/ProductHttpClient.java` | 20 | 0 |
| modificado | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/adapter/out/persistence/InvoicePersistenceMapper.java` | 2 | 1 |
| nuevo | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/config/HttpClientConfig.java` | 37 | 0 |
| modificado | `shopping-service/src/main/resources/application.yml` | 8 | 0 |
| modificado | `shopping-service/src/test/java/academy/digitallab/onlinestore/shopping/ShoppingServiceIntegrationTest.java` | 46 | 7 |

## Código que se modifica

### `docker-compose.yml`

````diff
@@ -58,11 +58,18 @@ services:
       SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/shoppingdb
       SPRING_DATASOURCE_USERNAME: store
       SPRING_DATASOURCE_PASSWORD: store
+      # Descubrimiento por DNS de Docker: nombres de servicio como host
+      CLIENTS_PRODUCT_URL: http://product-service:8091
+      CLIENTS_CUSTOMER_URL: http://customer-service:8092
     ports:
       - "8093:8093"
     depends_on:
       postgres:
         condition: service_healthy
+      product-service:
+        condition: service_started
+      customer-service:
+        condition: service_started
 
 volumes:
   pgdata:
````

### `shopping-service/pom.xml`

````diff
@@ -13,7 +13,7 @@
 
     <artifactId>shopping-service</artifactId>
     <name>shopping-service</name>
-    <description>Facturación (arquitectura hexagonal)</description>
+    <description>Facturación; orquesta product y customer (arquitectura hexagonal)</description>
 
     <dependencies>
         <dependency>
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/ShoppingServiceApplication.java`

````diff
@@ -4,8 +4,8 @@ import org.springframework.boot.SpringApplication;
 import org.springframework.boot.autoconfigure.SpringBootApplication;
 
 /**
- * Shopping Service — facturación. Guarda facturas que apuntan a clientes y productos solo por
- * su identificador: todavía no habla con los otros servicios.
+ * Shopping Service — facturación. Orquesta product-service y customer-service
+ * mediante RestClient + HTTP Interfaces (descubrimiento por DNS de Docker).
  */
 @SpringBootApplication
 public class ShoppingServiceApplication {
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/domain/model/Invoice.java`

````diff
@@ -4,27 +4,32 @@ import java.time.LocalDate;
 import java.util.List;
 
 /**
- * Factura. Del cliente solo guarda {@code customerId}: sus datos viven en customer-service.
+ * Factura. {@code customer} se enriquece bajo demanda desde customer-service.
  */
 public record Invoice(
         Long id,
         String numberInvoice,
         String description,
         Long customerId,
+        Customer customer,
         LocalDate createdAt,
         List<InvoiceItem> items,
         String state
 ) {
 
     public Invoice withId(Long newId) {
-        return new Invoice(newId, numberInvoice, description, customerId, createdAt, items, state);
+        return new Invoice(newId, numberInvoice, description, customerId, customer, createdAt, items, state);
     }
 
     public Invoice withState(String newState) {
-        return new Invoice(id, numberInvoice, description, customerId, createdAt, items, newState);
+        return new Invoice(id, numberInvoice, description, customerId, customer, createdAt, items, newState);
+    }
+
+    public Invoice withCustomer(Customer resolved) {
+        return new Invoice(id, numberInvoice, description, customerId, resolved, createdAt, items, state);
     }
 
     public Invoice withItems(List<InvoiceItem> newItems) {
-        return new Invoice(id, numberInvoice, description, customerId, createdAt, newItems, state);
+        return new Invoice(id, numberInvoice, description, customerId, customer, createdAt, newItems, state);
     }
 }
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/domain/model/InvoiceItem.java`

````diff
@@ -1,12 +1,17 @@
 package academy.digitallab.onlinestore.shopping.domain.model;
 
 /**
- * Ítem de factura. Del producto solo guarda {@code productId}: sus datos viven en product-service.
+ * Ítem de factura. {@code product} se enriquece bajo demanda desde product-service.
  */
 public record InvoiceItem(
         Long id,
         Double quantity,
         Double price,
-        Long productId
+        Long productId,
+        Product product
 ) {
+
+    public InvoiceItem withProduct(Product resolved) {
+        return new InvoiceItem(id, quantity, price, productId, resolved);
+    }
 }
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/domain/service/InvoiceService.java`

````diff
@@ -1,24 +1,35 @@
 package academy.digitallab.onlinestore.shopping.domain.service;
 
 import academy.digitallab.onlinestore.shopping.domain.exception.NotFoundException;
+import academy.digitallab.onlinestore.shopping.domain.model.Customer;
 import academy.digitallab.onlinestore.shopping.domain.model.Invoice;
+import academy.digitallab.onlinestore.shopping.domain.model.InvoiceItem;
 import academy.digitallab.onlinestore.shopping.domain.port.in.InvoiceUseCase;
+import academy.digitallab.onlinestore.shopping.domain.port.out.CustomerClientPort;
 import academy.digitallab.onlinestore.shopping.domain.port.out.InvoiceRepositoryPort;
+import academy.digitallab.onlinestore.shopping.domain.port.out.ProductClientPort;
 import org.springframework.stereotype.Service;
 import org.springframework.transaction.annotation.Transactional;
 
 import java.util.List;
 
 /**
- * Casos de uso de facturación. Depende solo del puerto de persistencia.
+ * Casos de uso de facturación. Orquesta product-service y customer-service a través
+ * de puertos de salida.
  */
 @Service
 public class InvoiceService implements InvoiceUseCase {
 
     private final InvoiceRepositoryPort invoiceRepository;
+    private final ProductClientPort productClient;
+    private final CustomerClientPort customerClient;
 
-    public InvoiceService(InvoiceRepositoryPort invoiceRepository) {
+    public InvoiceService(InvoiceRepositoryPort invoiceRepository,
+                          ProductClientPort productClient,
+                          CustomerClientPort customerClient) {
         this.invoiceRepository = invoiceRepository;
+        this.productClient = productClient;
+        this.customerClient = customerClient;
     }
 
     @Override
@@ -27,17 +38,38 @@ public class InvoiceService implements InvoiceUseCase {
         return invoiceRepository.findAll();
     }
 
+    /**
+     * Guarda la factura y después descuenta el stock de cada ítem llamando por HTTP a product-service.
+     *
+     * <p>Son dos bases de datos y ninguna transacción las cubre a la vez. No lleva
+     * {@code @Transactional} para no retener una conexión mientras se espera a la red: si el
+     * descuento falla, la factura <b>ya quedó guardada</b> y el stock no se movió. Es la
+     * inconsistencia que más adelante resuelven la saga y el outbox.
+     */
     @Override
-    @Transactional
     public Invoice create(Invoice invoice) {
-        return invoiceRepository.save(invoice.withState("CREATED"));
+        Invoice saved = invoiceRepository.save(invoice.withState("CREATED"));
+        saved.items().forEach(item -> productClient.updateStock(item.productId(), item.quantity()));
+        return saved;
     }
 
     @Override
     @Transactional(readOnly = true)
     public Invoice findById(Long id) {
-        return invoiceRepository.findById(id)
+        Invoice invoice = invoiceRepository.findById(id)
                 .orElseThrow(() -> new NotFoundException("Invoice not found: " + id));
+
+        // Enriquecer con el cliente
+        Customer customer = customerClient.getCustomer(invoice.customerId());
+        Invoice enriched = invoice.withCustomer(customer);
+
+        // Enriquecer cada ítem con su producto.
+        // FIX (bug del curso viejo): antes usaba item.getId() en vez de item.getProductId().
+        List<InvoiceItem> items = enriched.items().stream()
+                .map(item -> item.withProduct(productClient.getProduct(item.productId())))
+                .toList();
+
+        return enriched.withItems(items);
     }
 
     @Override
@@ -50,6 +82,7 @@ public class InvoiceService implements InvoiceUseCase {
                 changes.numberInvoice() != null ? changes.numberInvoice() : current.numberInvoice(),
                 changes.description() != null ? changes.description() : current.description(),
                 changes.customerId() != null ? changes.customerId() : current.customerId(),
+                null,
                 current.createdAt(),
                 changes.items() != null ? changes.items() : current.items(),
                 current.state());
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/adapter/in/web/WebMapper.java`

````diff
@@ -12,7 +12,7 @@ public class WebMapper {
 
     public Invoice toDomain(InvoiceRequest request) {
         var items = request.items().stream()
-                .map(i -> new InvoiceItem(null, i.quantity(), i.price(), i.productId()))
+                .map(i -> new InvoiceItem(null, i.quantity(), i.price(), i.productId(), null))
                 .toList();
         return new Invoice(
                 null,
@@ -20,6 +20,7 @@ public class WebMapper {
                 request.description(),
                 request.customerId(),
                 null,
+                null,
                 items,
                 null);
     }
@@ -33,12 +34,13 @@ public class WebMapper {
                 invoice.numberInvoice(),
                 invoice.description(),
                 invoice.customerId(),
+                invoice.customer(),
                 invoice.createdAt(),
                 items,
                 invoice.state());
     }
 
     private InvoiceItemResponse toResponse(InvoiceItem item) {
-        return new InvoiceItemResponse(item.id(), item.productId(), item.quantity(), item.price());
+        return new InvoiceItemResponse(item.id(), item.productId(), item.quantity(), item.price(), item.product());
     }
 }
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/adapter/in/web/dto/InvoiceDtos.java`

````diff
@@ -1,5 +1,7 @@
 package academy.digitallab.onlinestore.shopping.infrastructure.adapter.in.web.dto;
 
+import academy.digitallab.onlinestore.shopping.domain.model.Customer;
+import academy.digitallab.onlinestore.shopping.domain.model.Product;
 import jakarta.validation.Valid;
 import jakarta.validation.constraints.NotEmpty;
 import jakarta.validation.constraints.NotNull;
@@ -32,7 +34,8 @@ public final class InvoiceDtos {
             Long id,
             Long productId,
             Double quantity,
-            Double price) {
+            Double price,
+            Product product) {
     }
 
     public record InvoiceResponse(
@@ -40,6 +43,7 @@ public final class InvoiceDtos {
             String numberInvoice,
             String description,
             Long customerId,
+            Customer customer,
             LocalDate createdAt,
             List<InvoiceItemResponse> items,
             String state) {
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/adapter/out/persistence/InvoicePersistenceMapper.java`

````diff
@@ -15,7 +15,7 @@ import java.util.List;
 public class InvoicePersistenceMapper {
 
     public InvoiceItem toDomain(InvoiceItemEntity entity) {
-        return new InvoiceItem(entity.getId(), entity.getQuantity(), entity.getPrice(), entity.getProductId());
+        return new InvoiceItem(entity.getId(), entity.getQuantity(), entity.getPrice(), entity.getProductId(), null);
     }
 
     public InvoiceItemEntity toEntity(InvoiceItem item) {
@@ -29,6 +29,7 @@ public class InvoicePersistenceMapper {
                 entity.getNumberInvoice(),
                 entity.getDescription(),
                 entity.getCustomerId(),
+                null,
                 entity.getCreateAt(),
                 items,
                 entity.getState());
````

### `shopping-service/src/main/resources/application.yml`

````diff
@@ -18,6 +18,14 @@ spring:
 server:
   port: 8093
 
+# URLs de los servicios dependientes. Por defecto localhost; en Docker se sobreescriben
+# con los nombres DNS de los contenedores (ver perfil 'docker'/variables de entorno).
+clients:
+  product:
+    url: ${CLIENTS_PRODUCT_URL:http://localhost:8091}
+  customer:
+    url: ${CLIENTS_CUSTOMER_URL:http://localhost:8092}
+
 management:
   endpoints:
     web:
````

### `shopping-service/src/test/java/academy/digitallab/onlinestore/shopping/ShoppingServiceIntegrationTest.java`

````diff
@@ -1,13 +1,18 @@
 package academy.digitallab.onlinestore.shopping;
 
+import academy.digitallab.onlinestore.shopping.domain.model.Customer;
 import academy.digitallab.onlinestore.shopping.domain.model.Invoice;
 import academy.digitallab.onlinestore.shopping.domain.model.InvoiceItem;
+import academy.digitallab.onlinestore.shopping.domain.model.Product;
 import academy.digitallab.onlinestore.shopping.domain.port.in.InvoiceUseCase;
+import academy.digitallab.onlinestore.shopping.domain.port.out.CustomerClientPort;
+import academy.digitallab.onlinestore.shopping.domain.port.out.ProductClientPort;
 import org.junit.jupiter.api.Test;
 import org.springframework.beans.factory.annotation.Autowired;
 import org.springframework.boot.test.context.SpringBootTest;
 import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
 import org.springframework.test.context.ActiveProfiles;
+import org.springframework.test.context.bean.override.mockito.MockitoBean;
 import org.testcontainers.containers.PostgreSQLContainer;
 import org.testcontainers.junit.jupiter.Container;
 import org.testcontainers.junit.jupiter.Testcontainers;
@@ -15,9 +20,14 @@ import org.testcontainers.junit.jupiter.Testcontainers;
 import java.util.List;
 
 import static org.assertj.core.api.Assertions.assertThat;
+import static org.assertj.core.api.Assertions.assertThatThrownBy;
+import static org.mockito.ArgumentMatchers.any;
+import static org.mockito.Mockito.verify;
+import static org.mockito.Mockito.when;
 
 /**
- * Test de integración de shopping con PostgreSQL real (Testcontainers).
+ * Test de integración de shopping con PostgreSQL real (Testcontainers). Los puertos hacia
+ * product-service y customer-service se mockean para no depender de otros servicios.
  */
 @SpringBootTest
 @ActiveProfiles("postgres")
@@ -31,21 +41,50 @@ class ShoppingServiceIntegrationTest {
     @Autowired
     InvoiceUseCase invoiceUseCase;
 
+    @MockitoBean
+    ProductClientPort productClient;
+
+    @MockitoBean
+    CustomerClientPort customerClient;
+
     @Test
-    void createInvoiceAssignsCreatedState() {
-        Invoice created = invoiceUseCase.create(new Invoice(null, "0002", "compra", 1L, null,
-                List.of(new InvoiceItem(null, 3.0, 10.0, 1L)), null));
+    void createInvoiceDiscountsStockOfEachItem() {
+        Invoice created = invoiceUseCase.create(newInvoice("0002"));
 
         assertThat(created.id()).isNotNull();
         assertThat(created.state()).isEqualTo("CREATED");
+        verify(productClient).updateStock(1L, 3.0);
     }
 
+    /** Deja a la vista la inconsistencia: el stock no se descontó, pero la factura existe. */
     @Test
-    void seedInvoiceKeepsOnlyIdentifiers() {
+    void invoiceSurvivesWhenStockDiscountFails() {
+        when(productClient.updateStock(any(), any())).thenThrow(new RuntimeException("connection refused"));
+
+        assertThatThrownBy(() -> invoiceUseCase.create(newInvoice("0003"))).hasMessage("connection refused");
+
+        assertThat(invoiceUseCase.findAll()).extracting(Invoice::numberInvoice).contains("0003");
+    }
+
+    private static Invoice newInvoice(String number) {
+        return new Invoice(null, number, "compra", 1L, null, null,
+                List.of(new InvoiceItem(null, 3.0, 10.0, 1L, null)), null);
+    }
+
+    @Test
+    void findByIdEnrichesUsingProductIdNotItemId() {
         // La factura demo (data.sql) tiene id=1 con ítems cuyos product_id son 1, 2 y 3.
+        when(customerClient.getCustomer(1L)).thenReturn(new Customer(1L, "Andrés", "Guzmán", "a@b.com"));
+        when(productClient.getProduct(any())).thenReturn(new Product(0L, "p", "d", 1.0, 1.0));
+
         Invoice invoice = invoiceUseCase.findById(1L);
 
-        assertThat(invoice.customerId()).isEqualTo(1L);
-        assertThat(invoice.items()).extracting(InvoiceItem::productId).containsExactlyInAnyOrder(1L, 2L, 3L);
+        assertThat(invoice.customer()).isNotNull();
+        assertThat(invoice.items()).allSatisfy(item -> assertThat(item.product()).isNotNull());
+
+        // FIX del bug: se consulta por product_id (1,2,3), nunca por el id del ítem.
+        verify(productClient).getProduct(1L);
+        verify(productClient).getProduct(2L);
+        verify(productClient).getProduct(3L);
     }
 }
````

## Código nuevo

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/domain/model/Customer.java`

````java
package academy.digitallab.onlinestore.shopping.domain.model;

/**
 * Modelo de lectura de Cliente tal como lo expone customer-service.
 */
public record Customer(
        Long id,
        String firstName,
        String lastName,
        String email
) {
}
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/domain/model/Product.java`

````java
package academy.digitallab.onlinestore.shopping.domain.model;

/**
 * Modelo de lectura de Producto tal como lo expone product-service.
 * Es un DTO del dominio de shopping, no la entidad de otro servicio.
 */
public record Product(
        Long id,
        String name,
        String description,
        Double price,
        Double stock
) {
}
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/domain/port/out/CustomerClientPort.java`

````java
package academy.digitallab.onlinestore.shopping.domain.port.out;

import academy.digitallab.onlinestore.shopping.domain.model.Customer;

/**
 * Puerto de salida hacia customer-service.
 */
public interface CustomerClientPort {

    Customer getCustomer(Long id);
}
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/domain/port/out/ProductClientPort.java`

````java
package academy.digitallab.onlinestore.shopping.domain.port.out;

import academy.digitallab.onlinestore.shopping.domain.model.Product;

/**
 * Puerto de salida hacia product-service. El dominio no sabe si detrás hay HTTP,
 * mensajería o un stub; solo depende de esta abstracción.
 */
public interface ProductClientPort {

    Product getProduct(Long id);

    Product updateStock(Long id, Double quantity);
}
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/adapter/out/client/CustomerClientAdapter.java`

````java
package academy.digitallab.onlinestore.shopping.infrastructure.adapter.out.client;

import academy.digitallab.onlinestore.shopping.domain.model.Customer;
import academy.digitallab.onlinestore.shopping.domain.port.out.CustomerClientPort;
import org.springframework.stereotype.Component;

/**
 * Adaptador de salida hacia customer-service sobre el HTTP Interface.
 */
@Component
public class CustomerClientAdapter implements CustomerClientPort {

    private final CustomerHttpClient httpClient;

    public CustomerClientAdapter(CustomerHttpClient httpClient) {
        this.httpClient = httpClient;
    }

    @Override
    public Customer getCustomer(Long id) {
        return httpClient.getCustomer(id);
    }
}
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/adapter/out/client/CustomerHttpClient.java`

````java
package academy.digitallab.onlinestore.shopping.infrastructure.adapter.out.client;

import academy.digitallab.onlinestore.shopping.domain.model.Customer;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

/**
 * HTTP Interface de customer-service (Spring 7).
 */
@HttpExchange("/customers")
public interface CustomerHttpClient {

    @GetExchange("/{id}")
    Customer getCustomer(@PathVariable Long id);
}
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/adapter/out/client/ProductClientAdapter.java`

````java
package academy.digitallab.onlinestore.shopping.infrastructure.adapter.out.client;

import academy.digitallab.onlinestore.shopping.domain.model.Product;
import academy.digitallab.onlinestore.shopping.domain.port.out.ProductClientPort;
import org.springframework.stereotype.Component;

/**
 * Adaptador de salida hacia product-service sobre el HTTP Interface.
 *
 * <p>Todavía sin protección: si product-service no responde, el error llega tal cual a la factura.
 */
@Component
public class ProductClientAdapter implements ProductClientPort {

    private final ProductHttpClient httpClient;

    public ProductClientAdapter(ProductHttpClient httpClient) {
        this.httpClient = httpClient;
    }

    @Override
    public Product getProduct(Long id) {
        return httpClient.getProduct(id);
    }

    @Override
    public Product updateStock(Long id, Double quantity) {
        return httpClient.updateStock(id, quantity);
    }
}
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/adapter/out/client/ProductHttpClient.java`

````java
package academy.digitallab.onlinestore.shopping.infrastructure.adapter.out.client;

import academy.digitallab.onlinestore.shopping.domain.model.Product;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

/**
 * HTTP Interface de product-service (Spring 7). Reemplaza a Feign del curso viejo.
 */
@HttpExchange("/products")
public interface ProductHttpClient {

    @GetExchange("/{id}")
    Product getProduct(@PathVariable Long id);

    @GetExchange("/{id}/stock")
    Product updateStock(@PathVariable Long id, @RequestParam Double quantity);
}
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/config/HttpClientConfig.java`

````java
package academy.digitallab.onlinestore.shopping.infrastructure.config;

import academy.digitallab.onlinestore.shopping.infrastructure.adapter.out.client.CustomerHttpClient;
import academy.digitallab.onlinestore.shopping.infrastructure.adapter.out.client.ProductHttpClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

/**
 * Construye los HTTP Interfaces con RestClient. Las URLs se resuelven por configuración
 * (perfil local → localhost; en Docker → DNS de los contenedores vía variables de entorno).
 */
@Configuration
public class HttpClientConfig {

    private <T> T createClient(String baseUrl, Class<T> clientType) {
        RestClient restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
        return HttpServiceProxyFactory.builderFor(RestClientAdapter.create(restClient))
                .build()
                .createClient(clientType);
    }

    @Bean
    ProductHttpClient productHttpClient(@Value("${clients.product.url}") String baseUrl) {
        return createClient(baseUrl, ProductHttpClient.class);
    }

    @Bean
    CustomerHttpClient customerHttpClient(@Value("${clients.customer.url}") String baseUrl) {
        return createClient(baseUrl, CustomerHttpClient.class);
    }
}
````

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
