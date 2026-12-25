# T1 · 9 — Virtual threads

- Rama base: `t1_episodio_09_base`
- Rama final: `t1_episodio_09_final`

## Objetivo

Activar los virtual threads con una propiedad en los tres servicios y medir la diferencia. `GET /demo/slow` espera un
segundo, como una llamada de red lenta, y solo existe con el perfil `demo`. `scripts/carga/Carga.java` lanza 1.000
peticiones a la vez.

La demo se retira en el primer episodio de la temporada 2.

> Los comentarios `Ep. N` del código usan la numeración original del curso, que no coincide con la de los videos.

## Cómo usar

```bash
git checkout t1_episodio_09_base                    # el proyecto al empezar el video
git diff t1_episodio_09_base..t1_episodio_09_final                # todo lo que cambia
git checkout t1_episodio_09_final                   # el proyecto al terminar
```

## Archivos

| Estado | Archivo | Añadidas | Quitadas |
| --- | --- | ---: | ---: |
| modificado | `customer-service/src/main/resources/application.yml` | 3 | 0 |
| modificado | `product-service/src/main/java/academy/digitallab/onlinestore/product/ProductServiceApplication.java` | 1 | 1 |
| nuevo | `product-service/src/main/java/academy/digitallab/onlinestore/product/infrastructure/adapter/in/web/SlowDemoController.java` | 27 | 0 |
| modificado | `product-service/src/main/resources/application.yml` | 4 | 0 |
| nuevo | `scripts/carga/Carga.java` | 52 | 0 |
| modificado | `shopping-service/src/main/resources/application.yml` | 3 | 0 |

## Código que se modifica

### `customer-service/src/main/resources/application.yml`

````diff
@@ -1,6 +1,9 @@
 spring:
   application:
     name: customer-service
+  threads:
+    virtual:
+      enabled: true
   profiles:
     active: local
   jpa:
````

### `product-service/src/main/java/academy/digitallab/onlinestore/product/ProductServiceApplication.java`

````diff
@@ -8,7 +8,7 @@ import org.springframework.boot.autoconfigure.SpringBootApplication;
  *
  * <p>Arquitectura hexagonal: el dominio (modelos, puertos y casos de uso) no conoce
  * Spring ni JPA. La infraestructura provee los adaptadores REST (entrada) y de
- * persistencia (salida).
+ * persistencia (salida). Virtual threads habilitados vía {@code spring.threads.virtual.enabled}.
  */
 @SpringBootApplication
 public class ProductServiceApplication {
````

### `product-service/src/main/resources/application.yml`

````diff
@@ -1,6 +1,10 @@
 spring:
   application:
     name: product-service
+  # Java 25: virtual threads para el servidor web
+  threads:
+    virtual:
+      enabled: true
   # Perfil por defecto: local (H2). En Docker se activa 'postgres' vía SPRING_PROFILES_ACTIVE
   profiles:
     active: local
````

### `shopping-service/src/main/resources/application.yml`

````diff
@@ -1,6 +1,9 @@
 spring:
   application:
     name: shopping-service
+  threads:
+    virtual:
+      enabled: true
   profiles:
     active: local
   jpa:
````

## Código nuevo

### `product-service/src/main/java/academy/digitallab/onlinestore/product/infrastructure/adapter/in/web/SlowDemoController.java`

````java
package academy.digitallab.onlinestore.product.infrastructure.adapter.in.web;

import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoint lento para comparar hilos de plataforma y virtual threads. Simula una espera de red.
 * Solo existe con el perfil {@code demo}.
 */
@RestController
@RequestMapping("/demo")
@Profile("demo")
public class SlowDemoController {

    public record SlowResponse(boolean virtual, String thread) {
    }

    @GetMapping("/slow")
    public SlowResponse slow(@RequestParam(defaultValue = "1000") long ms) throws InterruptedException {
        Thread.sleep(ms);
        Thread current = Thread.currentThread();
        return new SlowResponse(current.isVirtual(), current.toString());
    }
}
````

### `scripts/carga/Carga.java`

````java
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;

/**
 * Lanza N peticiones a la vez y mide cuánto tardan en terminar todas.
 *
 * <p>Uso: java scripts/carga/Carga.java [url] [peticiones]
 */
public class Carga {

    public static void main(String[] args) throws Exception {
        String url = args.length > 0 ? args[0] : "http://localhost:8091/demo/slow?ms=1000";
        int total = args.length > 1 ? Integer.parseInt(args[1]) : 1000;

        HttpRequest request = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(60)).build();
        // Abre las conexiones de 50 en 50 para no desbordar la cola de entrada del sistema operativo.
        Semaphore opening = new Semaphore(50);

        try (var client = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build();
             var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            System.out.println(client.send(request, HttpResponse.BodyHandlers.ofString()).body());

            var tasks = new ArrayList<Callable<Boolean>>();
            for (int i = 0; i < total; i++) {
                tasks.add(() -> {
                    opening.acquire();
                    var response = client.sendAsync(request, HttpResponse.BodyHandlers.discarding());
                    Thread.sleep(5);
                    opening.release();
                    return response.get().statusCode() == 200;
                });
            }
            long start = System.nanoTime();
            int ok = 0;
            for (var result : executor.invokeAll(tasks)) {
                try {
                    ok += result.get() ? 1 : 0;
                } catch (Exception e) {
                    System.err.println("Fallo: " + e.getCause());
                }
            }
            System.out.printf("%d peticiones, %d correctas, %.1f s en total%n", total, ok, (System.nanoTime() - start) / 1e9);
        }
    }
}
````

## Probar

Primero sin virtual threads:

```bash
./mvnw -pl product-service spring-boot:run \
  -Dspring-boot.run.arguments="--spring.profiles.active=local,demo --spring.threads.virtual.enabled=false"
java scripts/carga/Carga.java                      # en otra terminal
```

Después, con virtual threads:

```bash
./mvnw -pl product-service spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=local,demo"
java scripts/carga/Carga.java
```

Resultado esperado: con hilos de plataforma tarda unos 5 segundos, porque Tomcat atiende 200 peticiones a la vez. Con
virtual threads baja a menos de 2. En la prueba de esta rama fueron 5,1 s y 1,6 s.
