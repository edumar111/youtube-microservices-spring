# T2 · 3 — Resilience4j

- Rama base: `t2_episodio_03_base`
- Rama final: `t2_episodio_03_final`

## Objetivo

Completar la protección de Shopping: circuit breaker para dejar de llamar a un servicio caído, timeouts de 2 segundos en
`RestClient` y el estado de los circuitos en Actuator. Customer deja el retry nativo y pasa a Resilience4j para tener
fallback y circuit breaker.

> Los comentarios `Ep. N` del código usan la numeración original del curso, que no coincide con la de los videos.

## Cómo usar

```bash
git checkout t2_episodio_03_base                    # el proyecto al empezar el video
git diff t2_episodio_03_base..t2_episodio_03_final                # todo lo que cambia
git checkout t2_episodio_03_final                   # el proyecto al terminar
```

## Archivos

| Estado | Archivo | Añadidas | Quitadas |
| --- | --- | ---: | ---: |
| modificado | `shopping-service/pom.xml` | 1 | 1 |
| modificado | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/adapter/out/client/CustomerClientAdapter.java` | 15 | 8 |
| modificado | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/adapter/out/client/ProductClientAdapter.java` | 8 | 2 |
| modificado | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/config/HttpClientConfig.java` | 18 | 0 |
| eliminado | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/config/NativeRetryConfig.java` | 0 | 10 |
| modificado | `shopping-service/src/main/resources/application.yml` | 30 | 2 |
| nuevo | `shopping-service/src/test/java/academy/digitallab/onlinestore/shopping/ResilienceFallbackTest.java` | 45 | 0 |
| eliminado | `shopping-service/src/test/java/academy/digitallab/onlinestore/shopping/RetryTest.java` | 0 | 58 |

## Código que se modifica

### `shopping-service/pom.xml`

````diff
@@ -33,7 +33,7 @@
             <artifactId>spring-boot-starter-actuator</artifactId>
         </dependency>
 
-        <!-- Ep. 8: Resilience4j (retry con fallback) -->
+        <!-- Ep. 8: Resilience4j (circuit breaker, retry, timeout, fallback) -->
         <dependency>
             <groupId>io.github.resilience4j</groupId>
             <artifactId>resilience4j-spring-boot4</artifactId>
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/adapter/out/client/CustomerClientAdapter.java`

````diff
@@ -2,29 +2,36 @@ package academy.digitallab.onlinestore.shopping.infrastructure.adapter.out.clien
 
 import academy.digitallab.onlinestore.shopping.domain.model.Customer;
 import academy.digitallab.onlinestore.shopping.domain.port.out.CustomerClientPort;
-import org.springframework.resilience.annotation.Retryable;
+import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
+import io.github.resilience4j.retry.annotation.Retry;
+import org.slf4j.Logger;
+import org.slf4j.LoggerFactory;
 import org.springframework.stereotype.Component;
 
 /**
- * Adaptador de salida hacia customer-service sobre el HTTP Interface.
- *
- * <p>Usa el retry <b>nativo de Spring 7</b> para compararlo con el de Resilience4j que lleva
- * {@link ProductClientAdapter}: no necesita dependencias, pero no ofrece fallback. Si se agotan
- * los intentos, el error original llega a quien hizo la llamada.
+ * Adaptador de salida hacia customer-service sobre el HTTP Interface, con Resilience4j (ep. 8).
  */
 @Component
 public class CustomerClientAdapter implements CustomerClientPort {
 
+    private static final Logger log = LoggerFactory.getLogger(CustomerClientAdapter.class);
+
     private final CustomerHttpClient httpClient;
 
     public CustomerClientAdapter(CustomerHttpClient httpClient) {
         this.httpClient = httpClient;
     }
 
-    // maxRetries = 2 son 3 intentos en total: el mismo comportamiento que max-attempts: 3.
     @Override
-    @Retryable(maxRetries = 2, delay = 300)
+    @CircuitBreaker(name = "customerClient")
+    @Retry(name = "customerClient", fallbackMethod = "getCustomerFallback")
     public Customer getCustomer(Long id) {
         return httpClient.getCustomer(id);
     }
+
+    @SuppressWarnings("unused")
+    private Customer getCustomerFallback(Long id, Throwable t) {
+        log.warn("Fallback getCustomer({}): customer-service no disponible ({})", id, t.toString());
+        return new Customer(id, "unavailable", "unavailable", "unavailable");
+    }
 }
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/adapter/out/client/ProductClientAdapter.java`

````diff
@@ -2,6 +2,7 @@ package academy.digitallab.onlinestore.shopping.infrastructure.adapter.out.clien
 
 import academy.digitallab.onlinestore.shopping.domain.model.Product;
 import academy.digitallab.onlinestore.shopping.domain.port.out.ProductClientPort;
+import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
 import io.github.resilience4j.retry.annotation.Retry;
 import org.slf4j.Logger;
 import org.slf4j.LoggerFactory;
@@ -10,8 +11,9 @@ import org.springframework.stereotype.Component;
 /**
  * Adaptador de salida hacia product-service sobre el HTTP Interface.
  *
- * <p>Ep. 8 — Retry con Resilience4j: cada llamada se reintenta y, si se agotan los intentos,
- * se ejecuta un fallback que degrada la respuesta en lugar de propagar el error.
+ * <p>Ep. 8 — Resiliencia con Resilience4j: cada llamada se protege con retry y circuit
+ * breaker; ante fallo definitivo se ejecuta un fallback que degrada la respuesta en lugar
+ * de propagar el error. El timeout se configura en el RestClient (ver {@code HttpClientConfig}).
  */
 @Component
 public class ProductClientAdapter implements ProductClientPort {
@@ -24,13 +26,17 @@ public class ProductClientAdapter implements ProductClientPort {
         this.httpClient = httpClient;
     }
 
+    // Orden de aspectos Resilience4j: Retry envuelve a CircuitBreaker. El fallback va en
+    // @Retry para que se agoten los reintentos (registrando fallos en el CB) antes de degradar.
     @Override
+    @CircuitBreaker(name = "productClient")
     @Retry(name = "productClient", fallbackMethod = "getProductFallback")
     public Product getProduct(Long id) {
         return httpClient.getProduct(id);
     }
 
     @Override
+    @CircuitBreaker(name = "productClient")
     @Retry(name = "productClient", fallbackMethod = "updateStockFallback")
     public Product updateStock(Long id, Double quantity) {
         return httpClient.updateStock(id, quantity);
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/config/HttpClientConfig.java`

````diff
@@ -5,20 +5,38 @@ import academy.digitallab.onlinestore.shopping.infrastructure.adapter.out.client
 import org.springframework.beans.factory.annotation.Value;
 import org.springframework.context.annotation.Bean;
 import org.springframework.context.annotation.Configuration;
+import org.springframework.http.client.SimpleClientHttpRequestFactory;
 import org.springframework.web.client.RestClient;
 import org.springframework.web.client.support.RestClientAdapter;
 import org.springframework.web.service.invoker.HttpServiceProxyFactory;
 
+import java.time.Duration;
+
 /**
  * Construye los HTTP Interfaces con RestClient. Las URLs se resuelven por configuración
  * (perfil local → localhost; en Docker → DNS de los contenedores vía variables de entorno).
+ *
+ * <p>Ep. 8 — se aplican timeouts de conexión y lectura; junto con retry/circuit breaker
+ * (Resilience4j en los adaptadores) completan las 4 técnicas: circuit breaker, retry,
+ * timeout y fallback.
  */
 @Configuration
 public class HttpClientConfig {
 
+    @Value("${clients.timeout.connect-ms:2000}")
+    private long connectTimeoutMs;
+
+    @Value("${clients.timeout.read-ms:2000}")
+    private long readTimeoutMs;
+
     private <T> T createClient(String baseUrl, Class<T> clientType) {
+        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
+        requestFactory.setConnectTimeout(Duration.ofMillis(connectTimeoutMs));
+        requestFactory.setReadTimeout(Duration.ofMillis(readTimeoutMs));
+
         RestClient restClient = RestClient.builder()
                 .baseUrl(baseUrl)
+                .requestFactory(requestFactory)
                 .build();
         return HttpServiceProxyFactory.builderFor(RestClientAdapter.create(restClient))
                 .build()
````

### `shopping-service/src/main/resources/application.yml`

````diff
@@ -25,24 +25,52 @@ clients:
     url: ${CLIENTS_PRODUCT_URL:http://localhost:8091}
   customer:
     url: ${CLIENTS_CUSTOMER_URL:http://localhost:8092}
+  timeout:
+    connect-ms: 2000
+    read-ms: 2000
 
-# Ep. 8 — Resilience4j: retry de las llamadas a product-service.
+# Ep. 8 — Resilience4j: circuit breaker y retry por cada cliente remoto.
 resilience4j:
+  circuitbreaker:
+    instances:
+      productClient:
+        sliding-window-type: COUNT_BASED
+        sliding-window-size: 10
+        minimum-number-of-calls: 5
+        failure-rate-threshold: 50
+        wait-duration-in-open-state: 10s
+        permitted-number-of-calls-in-half-open-state: 3
+        register-health-indicator: true
+      customerClient:
+        sliding-window-type: COUNT_BASED
+        sliding-window-size: 10
+        minimum-number-of-calls: 5
+        failure-rate-threshold: 50
+        wait-duration-in-open-state: 10s
+        permitted-number-of-calls-in-half-open-state: 3
+        register-health-indicator: true
   retry:
     instances:
       productClient:
         max-attempts: 3
         wait-duration: 300ms
+      customerClient:
+        max-attempts: 3
+        wait-duration: 300ms
 
 management:
   endpoints:
     web:
       exposure:
-        include: health,info,metrics,retries,retryevents
+        include: health,info,metrics,circuitbreakers,circuitbreakerevents
   endpoint:
     health:
       probes:
         enabled: true
+      show-details: always
+  health:
+    circuitbreakers:
+      enabled: true
 
 ---
 spring:
````

## Código nuevo

### `shopping-service/src/test/java/academy/digitallab/onlinestore/shopping/ResilienceFallbackTest.java`

````java
package academy.digitallab.onlinestore.shopping;

import academy.digitallab.onlinestore.shopping.domain.model.Product;
import academy.digitallab.onlinestore.shopping.domain.port.out.ProductClientPort;
import academy.digitallab.onlinestore.shopping.infrastructure.adapter.out.client.ProductHttpClient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Ep. 8 — verifica que, cuando product-service falla, el retry reintenta y el circuit
 * breaker deriva al fallback, que degrada la respuesta en lugar de propagar el error.
 * Usa H2 (perfil local) para no depender de Docker.
 */
@SpringBootTest
@ActiveProfiles("local")
class ResilienceFallbackTest {

    @Autowired
    ProductClientPort productClient;

    @MockitoBean
    ProductHttpClient productHttpClient;

    @Test
    void whenProductServiceFailsThenFallbackDegradesResponse() {
        when(productHttpClient.getProduct(any())).thenThrow(new RuntimeException("connection refused"));

        Product result = productClient.getProduct(99L);

        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(99L);
        assertThat(result.name()).isEqualTo("unavailable");
        // El retry (max-attempts=3) reintenta antes de caer al fallback.
        verify(productHttpClient, atLeast(2)).getProduct(99L);
    }
}
````

## Probar

```bash
docker compose up --build -d
docker compose stop product-service
curl http://localhost:8093/invoices/1              # repítelo dos o tres veces
curl http://localhost:8093/actuator/circuitbreakers
docker compose start product-service               # espera 10 segundos y repite
docker compose down -v
```

Resultado esperado: la factura responde con productos `unavailable` y `productClient` pasa a `OPEN`. Con Product de vuelta,
las siguientes llamadas lo llevan a `HALF_OPEN` y después a `CLOSED`. Los tests quedan en 9.
