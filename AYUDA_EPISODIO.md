# T1 · 7 — Testcontainers

- Rama base: `t1_episodio_07_base`
- Rama final: `t1_episodio_07_final`

## Objetivo

Probar los tres servicios contra un PostgreSQL real que se levanta en Docker solo durante los tests. `@ServiceConnection`
conecta Spring con el contenedor sin escribir URL ni contraseña.

> Los comentarios `Ep. N` del código usan la numeración original del curso, que no coincide con la de los videos.

## Cómo usar

```bash
git checkout t1_episodio_07_base                    # el proyecto al empezar el video
git diff t1_episodio_07_base..t1_episodio_07_final                # todo lo que cambia
git checkout t1_episodio_07_final                   # el proyecto al terminar
```

## Archivos

| Estado | Archivo | Añadidas | Quitadas |
| --- | --- | ---: | ---: |
| modificado | `customer-service/pom.xml` | 21 | 0 |
| nuevo | `customer-service/src/test/java/academy/digitallab/onlinestore/customer/CustomerServiceIntegrationTest.java` | 47 | 0 |
| modificado | `product-service/pom.xml` | 21 | 0 |
| nuevo | `product-service/src/test/java/academy/digitallab/onlinestore/product/ProductServiceIntegrationTest.java` | 56 | 0 |
| modificado | `shopping-service/pom.xml` | 21 | 0 |
| nuevo | `shopping-service/src/test/java/academy/digitallab/onlinestore/shopping/ShoppingServiceIntegrationTest.java` | 51 | 0 |

## Código que se modifica

### `customer-service/pom.xml`

````diff
@@ -49,6 +49,27 @@
             <artifactId>postgresql</artifactId>
             <scope>runtime</scope>
         </dependency>
+
+        <dependency>
+            <groupId>org.springframework.boot</groupId>
+            <artifactId>spring-boot-starter-test</artifactId>
+            <scope>test</scope>
+        </dependency>
+        <dependency>
+            <groupId>org.springframework.boot</groupId>
+            <artifactId>spring-boot-testcontainers</artifactId>
+            <scope>test</scope>
+        </dependency>
+        <dependency>
+            <groupId>org.testcontainers</groupId>
+            <artifactId>testcontainers-junit-jupiter</artifactId>
+            <scope>test</scope>
+        </dependency>
+        <dependency>
+            <groupId>org.testcontainers</groupId>
+            <artifactId>testcontainers-postgresql</artifactId>
+            <scope>test</scope>
+        </dependency>
     </dependencies>
 
     <build>
````

### `product-service/pom.xml`

````diff
@@ -49,6 +49,27 @@
             <artifactId>postgresql</artifactId>
             <scope>runtime</scope>
         </dependency>
+
+        <dependency>
+            <groupId>org.springframework.boot</groupId>
+            <artifactId>spring-boot-starter-test</artifactId>
+            <scope>test</scope>
+        </dependency>
+        <dependency>
+            <groupId>org.springframework.boot</groupId>
+            <artifactId>spring-boot-testcontainers</artifactId>
+            <scope>test</scope>
+        </dependency>
+        <dependency>
+            <groupId>org.testcontainers</groupId>
+            <artifactId>testcontainers-junit-jupiter</artifactId>
+            <scope>test</scope>
+        </dependency>
+        <dependency>
+            <groupId>org.testcontainers</groupId>
+            <artifactId>testcontainers-postgresql</artifactId>
+            <scope>test</scope>
+        </dependency>
     </dependencies>
 
     <build>
````

### `shopping-service/pom.xml`

````diff
@@ -49,6 +49,27 @@
             <artifactId>postgresql</artifactId>
             <scope>runtime</scope>
         </dependency>
+
+        <dependency>
+            <groupId>org.springframework.boot</groupId>
+            <artifactId>spring-boot-starter-test</artifactId>
+            <scope>test</scope>
+        </dependency>
+        <dependency>
+            <groupId>org.springframework.boot</groupId>
+            <artifactId>spring-boot-testcontainers</artifactId>
+            <scope>test</scope>
+        </dependency>
+        <dependency>
+            <groupId>org.testcontainers</groupId>
+            <artifactId>testcontainers-junit-jupiter</artifactId>
+            <scope>test</scope>
+        </dependency>
+        <dependency>
+            <groupId>org.testcontainers</groupId>
+            <artifactId>testcontainers-postgresql</artifactId>
+            <scope>test</scope>
+        </dependency>
     </dependencies>
 
     <build>
````

## Código nuevo

### `customer-service/src/test/java/academy/digitallab/onlinestore/customer/CustomerServiceIntegrationTest.java`

````java
package academy.digitallab.onlinestore.customer;

import academy.digitallab.onlinestore.customer.domain.model.Customer;
import academy.digitallab.onlinestore.customer.domain.port.in.CustomerUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test de integración con PostgreSQL real (Testcontainers) sobre el caso de uso de cliente.
 */
@SpringBootTest
@ActiveProfiles("postgres")
@Testcontainers
class CustomerServiceIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine");

    @Autowired
    CustomerUseCase customerUseCase;

    @Test
    void seedCustomerIsLoaded() {
        Customer customer = customerUseCase.findById(1L);
        assertThat(customer.firstName()).isEqualTo("Andrés");
        assertThat(customer.lastName()).isEqualTo("Guzmán");
        assertThat(customer.region().name()).isEqualTo("Sudamérica");
    }

    @Test
    void createCustomerAssignsCreatedState() {
        Customer created = customerUseCase.create(new Customer(
                null, "Ada", "Lovelace", "ada@example.com", "",
                new academy.digitallab.onlinestore.customer.domain.model.Region(4L, null), null));
        assertThat(created.id()).isNotNull();
        assertThat(created.state()).isEqualTo("CREATED");
    }
}
````

### `product-service/src/test/java/academy/digitallab/onlinestore/product/ProductServiceIntegrationTest.java`

````java
package academy.digitallab.onlinestore.product;

import academy.digitallab.onlinestore.product.domain.exception.InsufficientStockException;
import academy.digitallab.onlinestore.product.domain.model.Product;
import academy.digitallab.onlinestore.product.domain.port.in.ProductUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Test de integración con PostgreSQL real (Testcontainers), ejercitando el caso de uso
 * de producto sobre el adaptador de persistencia JPA y las semillas de data.sql.
 */
@SpringBootTest
@ActiveProfiles("postgres")
@Testcontainers
class ProductServiceIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine");

    @Autowired
    ProductUseCase productUseCase;

    @Test
    void seedsAreLoaded() {
        List<Product> products = productUseCase.findAll();
        assertThat(products).hasSize(3);
        assertThat(products).extracting(Product::name)
                .contains("adidas Cloudfoam Ultimate", "Spring Boot in Action");
    }

    @Test
    void updateStockDecrementsQuantity() {
        Product before = productUseCase.findById(1L);
        Product after = productUseCase.updateStock(1L, 2.0);
        assertThat(after.stock()).isEqualTo(before.stock() - 2.0);
    }

    @Test
    void updateStockFailsWhenInsufficient() {
        assertThatThrownBy(() -> productUseCase.updateStock(2L, 9999.0))
                .isInstanceOf(InsufficientStockException.class);
    }
}
````

### `shopping-service/src/test/java/academy/digitallab/onlinestore/shopping/ShoppingServiceIntegrationTest.java`

````java
package academy.digitallab.onlinestore.shopping;

import academy.digitallab.onlinestore.shopping.domain.model.Invoice;
import academy.digitallab.onlinestore.shopping.domain.model.InvoiceItem;
import academy.digitallab.onlinestore.shopping.domain.port.in.InvoiceUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test de integración de shopping con PostgreSQL real (Testcontainers).
 */
@SpringBootTest
@ActiveProfiles("postgres")
@Testcontainers
class ShoppingServiceIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine");

    @Autowired
    InvoiceUseCase invoiceUseCase;

    @Test
    void createInvoiceAssignsCreatedState() {
        Invoice created = invoiceUseCase.create(new Invoice(null, "0002", "compra", 1L, null,
                List.of(new InvoiceItem(null, 3.0, 10.0, 1L)), null));

        assertThat(created.id()).isNotNull();
        assertThat(created.state()).isEqualTo("CREATED");
    }

    @Test
    void seedInvoiceKeepsOnlyIdentifiers() {
        // La factura demo (data.sql) tiene id=1 con ítems cuyos product_id son 1, 2 y 3.
        Invoice invoice = invoiceUseCase.findById(1L);

        assertThat(invoice.customerId()).isEqualTo(1L);
        assertThat(invoice.items()).extracting(InvoiceItem::productId).containsExactlyInAnyOrder(1L, 2L, 3L);
    }
}
````

## Probar

```bash
./mvnw clean verify                                # con Docker encendido
./mvnw -pl product-service test                    # solo un servicio
```

Resultado esperado: `BUILD SUCCESS` con 7 tests (3 de Product, 2 de Customer y 2 de Shopping).
