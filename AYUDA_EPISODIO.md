# T1 · 8 — Configuración sin dolor

- Rama base: `t1_episodio_08_base`
- Rama final: `t1_episodio_08_final`

## Objetivo

Sacar la configuración del código. La conexión a PostgreSQL pasa a variables de entorno con valores por defecto, y H2 se
separa en el perfil `local`, que queda activo si no se indica otro. La misma imagen sirve para cualquier entorno.

> Los comentarios `Ep. N` del código usan la numeración original del curso, que no coincide con la de los videos.

## Cómo usar

```bash
git checkout t1_episodio_08_base                    # el proyecto al empezar el video
git diff t1_episodio_08_base..t1_episodio_08_final                # todo lo que cambia
git checkout t1_episodio_08_final                   # el proyecto al terminar
```

## Archivos

| Estado | Archivo | Añadidas | Quitadas |
| --- | --- | ---: | ---: |
| modificado | `customer-service/src/main/resources/application.yml` | 19 | 11 |
| modificado | `docker-compose.yml` | 11 | 2 |
| modificado | `product-service/src/main/resources/application.yml` | 20 | 11 |
| modificado | `shopping-service/src/main/resources/application.yml` | 19 | 11 |

## Código que se modifica

### `customer-service/src/main/resources/application.yml`

````diff
@@ -1,14 +1,8 @@
 spring:
   application:
     name: customer-service
-  datasource:
-    url: jdbc:h2:mem:customerdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
-    driver-class-name: org.h2.Driver
-    username: sa
-    password:
-  h2:
-    console:
-      enabled: true
+  profiles:
+    active: local
   jpa:
     hibernate:
       ddl-auto: none
@@ -31,13 +25,27 @@ management:
       probes:
         enabled: true
 
+---
+spring:
+  config:
+    activate:
+      on-profile: local
+  datasource:
+    url: jdbc:h2:mem:customerdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
+    driver-class-name: org.h2.Driver
+    username: sa
+    password:
+  h2:
+    console:
+      enabled: true
+
 ---
 spring:
   config:
     activate:
       on-profile: postgres
   datasource:
-    url: jdbc:postgresql://postgres:5432/customerdb
-    username: store
-    password: store
+    url: ${SPRING_DATASOURCE_URL:jdbc:postgresql://localhost:5432/customerdb}
+    username: ${SPRING_DATASOURCE_USERNAME:store}
+    password: ${SPRING_DATASOURCE_PASSWORD:store}
     driver-class-name: org.postgresql.Driver
````

### `docker-compose.yml`

````diff
@@ -1,5 +1,5 @@
-# Docker Compose del stack: PostgreSQL + los 3 microservicios. Dentro de la red
-# de Compose, cada contenedor encuentra a los demás por su nombre (por ejemplo, "postgres").
+# Docker Compose del stack: PostgreSQL + los 3 microservicios. Descubrimiento por DNS de Docker
+# (sin Eureka). Configuración 12-Factor por variables de entorno.
 services:
 
   postgres:
@@ -25,6 +25,9 @@ services:
       dockerfile: product-service/Dockerfile
     environment:
       SPRING_PROFILES_ACTIVE: postgres
+      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/productdb
+      SPRING_DATASOURCE_USERNAME: store
+      SPRING_DATASOURCE_PASSWORD: store
     ports:
       - "8091:8091"
     depends_on:
@@ -37,6 +40,9 @@ services:
       dockerfile: customer-service/Dockerfile
     environment:
       SPRING_PROFILES_ACTIVE: postgres
+      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/customerdb
+      SPRING_DATASOURCE_USERNAME: store
+      SPRING_DATASOURCE_PASSWORD: store
     ports:
       - "8092:8092"
     depends_on:
@@ -49,6 +55,9 @@ services:
       dockerfile: shopping-service/Dockerfile
     environment:
       SPRING_PROFILES_ACTIVE: postgres
+      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/shoppingdb
+      SPRING_DATASOURCE_USERNAME: store
+      SPRING_DATASOURCE_PASSWORD: store
     ports:
       - "8093:8093"
     depends_on:
````

### `product-service/src/main/resources/application.yml`

````diff
@@ -1,14 +1,9 @@
 spring:
   application:
     name: product-service
-  datasource:
-    url: jdbc:h2:mem:productdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
-    driver-class-name: org.h2.Driver
-    username: sa
-    password:
-  h2:
-    console:
-      enabled: true
+  # Perfil por defecto: local (H2). En Docker se activa 'postgres' vía SPRING_PROFILES_ACTIVE
+  profiles:
+    active: local
   jpa:
     hibernate:
       ddl-auto: none
@@ -31,13 +26,27 @@ management:
       probes:
         enabled: true
 
+---
+spring:
+  config:
+    activate:
+      on-profile: local
+  datasource:
+    url: jdbc:h2:mem:productdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
+    driver-class-name: org.h2.Driver
+    username: sa
+    password:
+  h2:
+    console:
+      enabled: true
+
 ---
 spring:
   config:
     activate:
       on-profile: postgres
   datasource:
-    url: jdbc:postgresql://postgres:5432/productdb
-    username: store
-    password: store
+    url: ${SPRING_DATASOURCE_URL:jdbc:postgresql://localhost:5432/productdb}
+    username: ${SPRING_DATASOURCE_USERNAME:store}
+    password: ${SPRING_DATASOURCE_PASSWORD:store}
     driver-class-name: org.postgresql.Driver
````

### `shopping-service/src/main/resources/application.yml`

````diff
@@ -1,14 +1,8 @@
 spring:
   application:
     name: shopping-service
-  datasource:
-    url: jdbc:h2:mem:shoppingdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
-    driver-class-name: org.h2.Driver
-    username: sa
-    password:
-  h2:
-    console:
-      enabled: true
+  profiles:
+    active: local
   jpa:
     hibernate:
       ddl-auto: none
@@ -31,13 +25,27 @@ management:
       probes:
         enabled: true
 
+---
+spring:
+  config:
+    activate:
+      on-profile: local
+  datasource:
+    url: jdbc:h2:mem:shoppingdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
+    driver-class-name: org.h2.Driver
+    username: sa
+    password:
+  h2:
+    console:
+      enabled: true
+
 ---
 spring:
   config:
     activate:
       on-profile: postgres
   datasource:
-    url: jdbc:postgresql://postgres:5432/shoppingdb
-    username: store
-    password: store
+    url: ${SPRING_DATASOURCE_URL:jdbc:postgresql://localhost:5432/shoppingdb}
+    username: ${SPRING_DATASOURCE_USERNAME:store}
+    password: ${SPRING_DATASOURCE_PASSWORD:store}
     driver-class-name: org.postgresql.Driver
````

## Probar

```bash
./mvnw -pl product-service spring-boot:run         # perfil local, con H2
```

```bash
docker compose up --build -d                       # perfil postgres, con variables de entorno
docker compose exec product-service env | grep SPRING_
curl http://localhost:8091/products
docker compose down -v
```

Resultado esperado: el arranque local muestra `The following 1 profile is active: "local"`; en Docker se ven las variables
`SPRING_DATASOURCE_*` y el servicio responde los mismos 3 productos.
