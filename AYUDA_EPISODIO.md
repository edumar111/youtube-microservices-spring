# T2 · 2 — Retry

- Rama base: `t2_episodio_02_base`
- Rama final: `t2_episodio_02_final`

## Objetivo

Reintentar las llamadas que fallan, con dos herramientas para comparar:

- **Resilience4j** en `ProductClientAdapter`: `@Retry` con `fallbackMethod`.
- **Spring 7** en `CustomerClientAdapter`: `@Retryable`, sin dependencias nuevas y sin fallback.

Las dos hacen 3 intentos. La diferencia está en qué pasa cuando se agotan.

> Los comentarios `Ep. N` del código usan la numeración original del curso, que no coincide con la de los videos.

## Cómo usar

```bash
git checkout t2_episodio_02_base                    # el proyecto al empezar el video
git diff t2_episodio_02_base..t2_episodio_02_final                # todo lo que cambia
git checkout t2_episodio_02_final                   # el proyecto al terminar
```

## Archivos

| Estado | Archivo | Añadidas | Quitadas |
| --- | --- | ---: | ---: |
| modificado | `shopping-service/pom.xml` | 12 | 0 |
| modificado | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/adapter/out/client/CustomerClientAdapter.java` | 7 | 0 |
| modificado | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/adapter/out/client/ProductClientAdapter.java` | 26 | 1 |
| nuevo | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/config/NativeRetryConfig.java` | 10 | 0 |
| modificado | `shopping-service/src/main/resources/application.yml` | 9 | 1 |
| nuevo | `shopping-service/src/test/java/academy/digitallab/onlinestore/shopping/RetryTest.java` | 58 | 0 |

## Código que se modifica

### `shopping-service/pom.xml`

````diff
@@ -33,6 +33,18 @@
             <artifactId>spring-boot-starter-actuator</artifactId>
         </dependency>
 
+        <!-- Ep. 8: Resilience4j (retry con fallback) -->
+        <dependency>
+            <groupId>io.github.resilience4j</groupId>
+            <artifactId>resilience4j-spring-boot4</artifactId>
+            <version>2.4.0</version>
+        </dependency>
+        <!-- Resilience4j usa aspectos (pointcuts AspectJ); Spring AOP ya viene por spring-context -->
+        <dependency>
+            <groupId>org.aspectj</groupId>
+            <artifactId>aspectjweaver</artifactId>
+        </dependency>
+
         <dependency>
             <groupId>com.h2database</groupId>
             <artifactId>h2</artifactId>
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/adapter/out/client/CustomerClientAdapter.java`

````diff
@@ -2,10 +2,15 @@ package academy.digitallab.onlinestore.shopping.infrastructure.adapter.out.clien
 
 import academy.digitallab.onlinestore.shopping.domain.model.Customer;
 import academy.digitallab.onlinestore.shopping.domain.port.out.CustomerClientPort;
+import org.springframework.resilience.annotation.Retryable;
 import org.springframework.stereotype.Component;
 
 /**
  * Adaptador de salida hacia customer-service sobre el HTTP Interface.
+ *
+ * <p>Usa el retry <b>nativo de Spring 7</b> para compararlo con el de Resilience4j que lleva
+ * {@link ProductClientAdapter}: no necesita dependencias, pero no ofrece fallback. Si se agotan
+ * los intentos, el error original llega a quien hizo la llamada.
  */
 @Component
 public class CustomerClientAdapter implements CustomerClientPort {
@@ -16,7 +21,9 @@ public class CustomerClientAdapter implements CustomerClientPort {
         this.httpClient = httpClient;
     }
 
+    // maxRetries = 2 son 3 intentos en total: el mismo comportamiento que max-attempts: 3.
     @Override
+    @Retryable(maxRetries = 2, delay = 300)
     public Customer getCustomer(Long id) {
         return httpClient.getCustomer(id);
     }
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/adapter/out/client/ProductClientAdapter.java`

````diff
@@ -2,16 +2,22 @@ package academy.digitallab.onlinestore.shopping.infrastructure.adapter.out.clien
 
 import academy.digitallab.onlinestore.shopping.domain.model.Product;
 import academy.digitallab.onlinestore.shopping.domain.port.out.ProductClientPort;
+import io.github.resilience4j.retry.annotation.Retry;
+import org.slf4j.Logger;
+import org.slf4j.LoggerFactory;
 import org.springframework.stereotype.Component;
 
 /**
  * Adaptador de salida hacia product-service sobre el HTTP Interface.
  *
- * <p>Todavía sin protección: si product-service no responde, el error llega tal cual a la factura.
+ * <p>Ep. 8 — Retry con Resilience4j: cada llamada se reintenta y, si se agotan los intentos,
+ * se ejecuta un fallback que degrada la respuesta en lugar de propagar el error.
  */
 @Component
 public class ProductClientAdapter implements ProductClientPort {
 
+    private static final Logger log = LoggerFactory.getLogger(ProductClientAdapter.class);
+
     private final ProductHttpClient httpClient;
 
     public ProductClientAdapter(ProductHttpClient httpClient) {
@@ -19,12 +25,31 @@ public class ProductClientAdapter implements ProductClientPort {
     }
 
     @Override
+    @Retry(name = "productClient", fallbackMethod = "getProductFallback")
     public Product getProduct(Long id) {
         return httpClient.getProduct(id);
     }
 
     @Override
+    @Retry(name = "productClient", fallbackMethod = "updateStockFallback")
     public Product updateStock(Long id, Double quantity) {
         return httpClient.updateStock(id, quantity);
     }
+
+    /** Fallback de lectura: devuelve un producto degradado para no romper la factura. */
+    @SuppressWarnings("unused")
+    private Product getProductFallback(Long id, Throwable t) {
+        log.warn("Fallback getProduct({}): product-service no disponible ({})", id, t.toString());
+        return new Product(id, "unavailable", "product-service no disponible", 0.0, 0.0);
+    }
+
+    /**
+     * Fallback de escritura del stock. Se registra el fallo y se acepta la inconsistencia
+     * conocida (la factura ya está creada). Ep. 12 lo resuelve con Saga + Outbox sobre Kafka.
+     */
+    @SuppressWarnings("unused")
+    private Product updateStockFallback(Long id, Double quantity, Throwable t) {
+        log.warn("Fallback updateStock({}, {}): no se pudo descontar stock ({})", id, quantity, t.toString());
+        return null;
+    }
 }
````

### `shopping-service/src/main/resources/application.yml`

````diff
@@ -26,11 +26,19 @@ clients:
   customer:
     url: ${CLIENTS_CUSTOMER_URL:http://localhost:8092}
 
+# Ep. 8 — Resilience4j: retry de las llamadas a product-service.
+resilience4j:
+  retry:
+    instances:
+      productClient:
+        max-attempts: 3
+        wait-duration: 300ms
+
 management:
   endpoints:
     web:
       exposure:
-        include: health,info,metrics
+        include: health,info,metrics,retries,retryevents
   endpoint:
     health:
       probes:
````

## Código nuevo

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/config/NativeRetryConfig.java`

````java
package academy.digitallab.onlinestore.shopping.infrastructure.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.resilience.annotation.EnableResilientMethods;

/** Activa {@code @Retryable}, el retry nativo de Spring 7. */
@Configuration
@EnableResilientMethods
public class NativeRetryConfig {
}
````

### `shopping-service/src/test/java/academy/digitallab/onlinestore/shopping/RetryTest.java`

````java
package academy.digitallab.onlinestore.shopping;

import academy.digitallab.onlinestore.shopping.domain.model.Product;
import academy.digitallab.onlinestore.shopping.domain.port.out.CustomerClientPort;
import academy.digitallab.onlinestore.shopping.domain.port.out.ProductClientPort;
import academy.digitallab.onlinestore.shopping.infrastructure.adapter.out.client.CustomerHttpClient;
import academy.digitallab.onlinestore.shopping.infrastructure.adapter.out.client.ProductHttpClient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Compara los dos retries: ambos hacen 3 intentos, pero solo Resilience4j degrada la respuesta.
 * Usa H2 (perfil local) para no depender de Docker.
 */
@SpringBootTest
@ActiveProfiles("local")
class RetryTest {

    @Autowired
    ProductClientPort productClient;

    @Autowired
    CustomerClientPort customerClient;

    @MockitoBean
    ProductHttpClient productHttpClient;

    @MockitoBean
    CustomerHttpClient customerHttpClient;

    @Test
    void resilience4jRetriesAndThenFallsBack() {
        when(productHttpClient.getProduct(99L)).thenThrow(new RuntimeException("connection refused"));

        Product result = productClient.getProduct(99L);

        assertThat(result.name()).isEqualTo("unavailable");
        verify(productHttpClient, times(3)).getProduct(99L);
    }

    @Test
    void nativeRetryRetriesAndThenPropagatesTheError() {
        when(customerHttpClient.getCustomer(99L)).thenThrow(new RuntimeException("connection refused"));

        assertThatThrownBy(() -> customerClient.getCustomer(99L)).hasMessage("connection refused");

        verify(customerHttpClient, times(3)).getCustomer(99L);
    }
}
````

## Probar

```bash
docker compose up --build -d
docker compose stop product-service
curl http://localhost:8093/invoices/1              # productos "unavailable"
curl -i -H 'Content-Type: application/json' \
  -d '{"numberInvoice":"0002","description":"compra","customerId":1,"items":[{"productId":1,"quantity":1,"price":178.89}]}' \
  http://localhost:8093/invoices
docker compose logs shopping-service | grep Fallback

docker compose start product-service && docker compose stop customer-service
curl -i http://localhost:8093/invoices/1
docker compose down -v
```

Resultado esperado: sin Product, la factura se lee con productos `unavailable` y crear responde `201` aunque el stock no se
descuente: el fallback oculta el error, no lo resuelve. Sin Customer responde `500`, porque el retry nativo no tiene
fallback. Los tests quedan en 10.

Espera 30 segundos después de apagar cada servicio. Sin timeouts, la primera llamada puede quedarse esperando más de un minuto.
