# T2 · 9 — Todo el sistema con un comando

- Rama base: `t2_episodio_09_base`
- Rama final: `t2_episodio_09_final`

## Objetivo

Reunir todo en `docker-compose.all.yml` y un `Makefile`, y preparar el backend para la tienda en Angular: cliente PKCE
`store-spa`, CORS en Kong y en `auth-server`, catálogo público, página de login propia y catálogo de 593 productos con
imagen.

> Los comentarios `Ep. N` del código usan la numeración original del curso, que no coincide con la de los videos.

## Cómo usar

```bash
git checkout t2_episodio_09_base                    # el proyecto al empezar el video
git diff t2_episodio_09_base..t2_episodio_09_final                # todo lo que cambia
git checkout t2_episodio_09_final                   # el proyecto al terminar
```

## Archivos

| Estado | Archivo | Añadidas | Quitadas |
| --- | --- | ---: | ---: |
| nuevo | `Makefile` | 30 | 0 |
| modificado | `README.md` | 115 | 4 |
| modificado | `auth-server/pom.xml` | 5 | 0 |
| modificado | `auth-server/src/main/java/academy/digitallab/onlinestore/authserver/config/AuthorizationServerConfig.java` | 54 | 3 |
| nuevo | `auth-server/src/main/java/academy/digitallab/onlinestore/authserver/web/LoginController.java` | 17 | 0 |
| nuevo | `auth-server/src/main/resources/templates/login.html` | 61 | 0 |
| nuevo | `data/README.md` | 39 | 0 |
| nuevo | `data/catalog.json` | 7118 | 0 |
| nuevo | `data/catalog_import.sql` | 605 | 0 |
| nuevo | `data/temu_productos_TI_computacion_593.xlsx` | - | - |
| nuevo | `docker-compose.all.yml` | 8 | 0 |
| modificado | `docker-compose.yml` | 2 | 1 |
| nuevo | `docs/PLAN-IMPLEMENTACION.md` | 187 | 0 |
| nuevo | `docs/TDD-vs-TESTCONTAINERS.md` | 165 | 0 |
| modificado | `kong/kong.yml` | 21 | 0 |
| modificado | `product-service/src/main/java/academy/digitallab/onlinestore/product/domain/model/Product.java` | 5 | 4 |
| modificado | `product-service/src/main/java/academy/digitallab/onlinestore/product/domain/service/ProductService.java` | 2 | 0 |
| modificado | `product-service/src/main/java/academy/digitallab/onlinestore/product/infrastructure/adapter/in/web/WebMapper.java` | 3 | 1 |
| modificado | `product-service/src/main/java/academy/digitallab/onlinestore/product/infrastructure/adapter/in/web/dto/ProductDtos.java` | 2 | 0 |
| modificado | `product-service/src/main/java/academy/digitallab/onlinestore/product/infrastructure/adapter/out/persistence/ProductPersistenceMapper.java` | 2 | 0 |
| modificado | `product-service/src/main/java/academy/digitallab/onlinestore/product/infrastructure/adapter/out/persistence/entity/ProductEntity.java` | 11 | 0 |
| modificado | `product-service/src/main/java/academy/digitallab/onlinestore/product/infrastructure/config/SecurityConfig.java` | 13 | 3 |
| modificado | `product-service/src/main/resources/application.yml` | 13 | 0 |
| nuevo | `product-service/src/main/resources/data-catalog.sql` | 610 | 0 |
| modificado | `product-service/src/main/resources/schema.sql` | 4 | 0 |
| modificado | `product-service/src/test/java/academy/digitallab/onlinestore/product/ProductSecurityWebTest.java` | 21 | 10 |
| nuevo | `scripts/catalog/README.md` | 78 | 0 |
| nuevo | `scripts/catalog/generate_catalog_sql.py` | 208 | 0 |

## Código que se modifica

### `README.md`

````diff
@@ -1,10 +1,121 @@
 # youtube-microservices-spring
 
 Código del curso **"Microservicios Modernos con Spring Boot 4 y Java 25"** — Digital Lab Academy (Eduardo Marchena).
+Tienda online (product · customer · shopping) con arquitectura hexagonal y un **frontend Angular**.
 
-Esta rama es un punto del curso. Abre **`AYUDA_EPISODIO.md`**: explica el episodio, el código que cambia y cómo probarlo.
+- **Backend (este repo):** https://github.com/edumar111/youtube-microservices-spring
+- **Frontend (Angular):** https://github.com/edumar111/youtube-frontend-angular
 
-**Requisitos:** JDK 25 (exporta `JAVA_HOME`). No necesitas instalar Maven: usa `./mvnw`. Docker hace falta a partir del
-episodio de Docker y Compose.
+**Stack:** Java 25 · Spring Boot 4.0.x · Maven · PostgreSQL · Docker/Compose · Testcontainers ·
+Resilience4j · Kong · OpenTelemetry (Jaeger) · Spring Authorization Server · Kafka (Saga/Outbox) ·
+Prometheus/Grafana · Angular 22.
 
-El proyecto terminado está en la rama `main`.
+---
+
+## 🚀 Levantar TODO el proyecto (paso a paso)
+
+### 0) Requisitos
+- **JDK 25** (Temurin). Exporta `JAVA_HOME` a tu JDK 25 (solo para compilar/tests; no hace falta para Docker).
+- **Docker** (Docker Desktop) corriendo.
+- **Node 22** (para el frontend). Con nvm: `nvm install 22 && nvm use 22`.
+- No necesitas Maven ni Angular CLI instalados: se usan `./mvnw` y la CLI local del frontend.
+
+### 1) Backend completo (microservicios + infraestructura)
+Levanta Postgres, Authorization Server, Kafka, product/customer/shopping, Kong, Jaeger, Prometheus y Grafana:
+```bash
+cd youtube-microservices-spring
+make up
+# equivale a: docker compose -f docker-compose.all.yml up --build -d
+make ps          # ver estado
+```
+> Primera vez: construye las imágenes (compila cada servicio dentro de su contenedor), tarda varios minutos.
+
+### 2) Frontend (Angular)
+En **otra terminal**, clona/entra al repo del frontend y arráncalo:
+```bash
+git clone https://github.com/edumar111/youtube-frontend-angular
+cd youtube-frontend-angular
+nvm use 22
+npm install
+npm start                 # http://localhost:4200
+```
+
+### 3) Probar la tienda
+Abre **http://localhost:4200**:
+1. **Navega y busca** el catálogo y **agrega al carrito** — todo **anónimo** (sin login).
+2. Pulsa **"Ir a pagar"** → te pedirá **iniciar sesión** (login estilizado del Authorization Server).
+3. Tras pagar verás la factura pasar de **PENDING → CONFIRMED** (saga con Kafka).
+
+**Credenciales de demo:** usuario `user` · contraseña `password`.
+
+### 4) Apagar todo
+```bash
+# backend
+make down
+# frontend: Ctrl+C en la terminal de 'npm start'
+```
+
+---
+
+## 🌐 URLs y puertos
+
+| Servicio | URL | Notas |
+|---|---|---|
+| Frontend (Angular) | http://localhost:4200 | tienda |
+| API Gateway (Kong) | http://localhost:8000 | entrada única a la API |
+| Kong Admin | http://localhost:8001 | administración de Kong |
+| Authorization Server | http://localhost:9000 | login OIDC (`/login`) |
+| product-service | http://localhost:8091 | catálogo (GET público) |
+| customer-service | http://localhost:8092 | clientes |
+| shopping-service | http://localhost:8093 | facturación (saga) |
+| Jaeger (trazas) | http://localhost:16686 | OpenTelemetry |
+| Prometheus | http://localhost:9090 | métricas |
+| Grafana | http://localhost:3000 | dashboards (admin/admin) |
+| PostgreSQL | localhost:5432 | store/store |
+| Kafka | localhost:9092 | saga/outbox |
+
+**Token de servicio (client_credentials):** `make token`
+
+---
+
+## ✅ Compilar y ejecutar los tests
+
+```bash
+export JAVA_HOME=<ruta-a-tu-JDK-25>
+./mvnw clean verify        # 5 módulos, tests de integración con Testcontainers (requiere Docker)
+```
+
+## Ejecutar un servicio en local (sin Docker, perfil H2)
+```bash
+./mvnw -pl product-service spring-boot:run     # H2 en memoria, sin dependencias
+```
+
+---
+
+## 🧭 Arquitectura (resumen)
+
+Cada microservicio usa **arquitectura hexagonal**: `domain` (modelos, puertos, casos de uso) aislado de
+`infrastructure` (adaptadores REST y de persistencia). Decisiones canónicas: **sin Eureka** (DNS de Docker),
+**sin Config Server** (config 12-Factor), **sin Feign** (RestClient + HTTP Interfaces), **sin Keycloak**
+(Spring Authorization Server), **API Gateway = Kong**.
+
+| Módulo | Puerto | Responsabilidad |
+|---|---|---|
+| auth-server | 9000 | Emite JWT (OAuth2/OIDC) |
+| product-service | 8091 | Catálogo (catálogo público; escrituras protegidas) |
+| customer-service | 8092 | Clientes y regiones |
+| shopping-service | 8093 | Facturación; saga + outbox |
+
+## 🌿 Ramas por episodio
+`main` es el estado más avanzado. Hay una rama por episodio: `01-multimodulo` … `15-spring-ai` y `16-frontend`.
+
+## 📚 Documentación
+Ver la carpeta [`docs/`](docs/):
+- `PLAN-IMPLEMENTACION.md` — plan completo de la migración (ep. 1–15).
+- `TDD-vs-TESTCONTAINERS.md` — tests: unitarios vs integración; TDD vs Testcontainers.
+
+## 🛠️ Solución de problemas
+- **`make up` falla al construir:** asegúrate de que Docker está corriendo y hay espacio en disco.
+- **Testcontainers no encuentra Docker / cuelgues:** exporta `DOCKER_CONFIG=/tmp/empty-docker-config` para evitar el credential helper.
+- **El frontend no arranca:** usa Node 22 (`nvm use 22`); la CLI de Angular exige `^22.22.3 || ^24.15.0`.
+- **El catálogo no carga en la web:** revisa que Kong (`:8000`) y product-service estén arriba (`make ps`).
````

### `auth-server/pom.xml`

````diff
@@ -24,6 +24,11 @@
             <groupId>org.springframework.boot</groupId>
             <artifactId>spring-boot-starter-web</artifactId>
         </dependency>
+        <!-- Página de login personalizada (estilo Temu) -->
+        <dependency>
+            <groupId>org.springframework.boot</groupId>
+            <artifactId>spring-boot-starter-thymeleaf</artifactId>
+        </dependency>
         <dependency>
             <groupId>org.springframework.boot</groupId>
             <artifactId>spring-boot-starter-actuator</artifactId>
````

### `auth-server/src/main/java/academy/digitallab/onlinestore/authserver/config/AuthorizationServerConfig.java`

````diff
@@ -23,14 +23,21 @@ import org.springframework.security.config.annotation.web.configuration.OAuth2Au
 import org.springframework.security.config.annotation.web.configurers.oauth2.server.authorization.OAuth2AuthorizationServerConfigurer;
 import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;
 import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
+import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;
+import org.springframework.security.oauth2.core.oidc.OidcScopes;
 import org.springframework.security.provisioning.InMemoryUserDetailsManager;
 import org.springframework.security.web.SecurityFilterChain;
 import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
+import org.springframework.web.cors.CorsConfiguration;
+import org.springframework.web.cors.CorsConfigurationSource;
+import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
 
 import java.security.KeyPair;
 import java.security.KeyPairGenerator;
 import java.security.interfaces.RSAPrivateKey;
 import java.security.interfaces.RSAPublicKey;
+import java.time.Duration;
+import java.util.List;
 import java.util.UUID;
 
 /**
@@ -52,6 +59,8 @@ public class AuthorizationServerConfig {
                 .securityMatcher(authorizationServer.getEndpointsMatcher())
                 .with(authorizationServer, server -> server.oidc(Customizer.withDefaults()))
                 .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
+                // CORS para que la SPA (Angular) pueda hacer el intercambio de token (PKCE) y consultar JWKS.
+                .cors(Customizer.withDefaults())
                 .csrf(csrf -> csrf.ignoringRequestMatchers(authorizationServer.getEndpointsMatcher()))
                 .exceptionHandling(e -> e.authenticationEntryPoint(
                         new LoginUrlAuthenticationEntryPoint("/login")));
@@ -64,9 +73,11 @@ public class AuthorizationServerConfig {
     public SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) throws Exception {
         http
                 .authorizeHttpRequests(auth -> auth
-                        .requestMatchers("/actuator/health/**").permitAll()
+                        .requestMatchers("/actuator/health/**", "/login").permitAll()
                         .anyRequest().authenticated())
-                .formLogin(Customizer.withDefaults());
+                .cors(Customizer.withDefaults())
+                // Página de login personalizada (estilo de la tienda), servida por LoginController.
+                .formLogin(form -> form.loginPage("/login").permitAll());
         return http.build();
     }
 
@@ -100,7 +111,47 @@ public class AuthorizationServerConfig {
                 .scope("invoice.write")
                 .clientSettings(ClientSettings.builder().requireAuthorizationConsent(false).build())
                 .build();
-        return new InMemoryRegisteredClientRepository(storeClient);
+
+        // Cliente público para la SPA Angular (Authorization Code + PKCE, sin secreto).
+        RegisteredClient storeSpa = RegisteredClient.withId(UUID.randomUUID().toString())
+                .clientId("store-spa")
+                .clientAuthenticationMethod(ClientAuthenticationMethod.NONE)
+                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
+                .authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN)
+                .redirectUri("http://localhost:4200")
+                .redirectUri("http://localhost:4200/index.html")
+                .postLogoutRedirectUri("http://localhost:4200")
+                .scope(OidcScopes.OPENID)
+                .scope(OidcScopes.PROFILE)
+                .scope("product.read")
+                .scope("customer.read")
+                .scope("invoice.read")
+                .scope("invoice.write")
+                .clientSettings(ClientSettings.builder()
+                        .requireProofKey(true)              // PKCE obligatorio
+                        .requireAuthorizationConsent(false)
+                        .build())
+                // La sesión de la tienda dura 1 hora (por defecto, 5 minutos). Un cliente público no
+                // recibe refresh token, así que al caducar hay que volver a iniciar sesión.
+                .tokenSettings(TokenSettings.builder()
+                        .accessTokenTimeToLive(Duration.ofHours(1))
+                        .build())
+                .build();
+
+        return new InMemoryRegisteredClientRepository(storeClient, storeSpa);
+    }
+
+    /** CORS para el origen de la SPA (Angular en http://localhost:4200). */
+    @Bean
+    public CorsConfigurationSource corsConfigurationSource() {
+        CorsConfiguration config = new CorsConfiguration();
+        config.setAllowedOrigins(List.of("http://localhost:4200"));
+        config.setAllowedMethods(List.of("GET", "POST", "OPTIONS"));
+        config.setAllowedHeaders(List.of("*"));
+        config.setAllowCredentials(true);
+        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
+        source.registerCorsConfiguration("/**", config);
+        return source;
     }
 
     /** Fuente de claves JWK (RSA) para firmar los tokens. */
````

### `docker-compose.yml`

````diff
@@ -61,7 +61,8 @@ services:
       context: .
       dockerfile: product-service/Dockerfile
     environment:
-      SPRING_PROFILES_ACTIVE: postgres
+      # perfil docker => carga el catálogo real (593 productos) como semilla permanente
+      SPRING_PROFILES_ACTIVE: postgres,docker
       SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/productdb
       SPRING_DATASOURCE_USERNAME: store
       SPRING_DATASOURCE_PASSWORD: store
````

### `kong/kong.yml`

````diff
@@ -11,6 +11,10 @@ services:
         paths:
           - /products
         strip_path: false
+      - name: categories
+        paths:
+          - /categories
+        strip_path: false
 
   - name: customer-service
     url: http://customer-service:8092
@@ -38,6 +42,23 @@ plugins:
     config:
       minute: 60
       policy: local
+  # CORS para la SPA Angular (ep. 4 del mini-curso de frontend). Kong responde el preflight.
+  - name: cors
+    config:
+      origins:
+        - http://localhost:4200
+      methods:
+        - GET
+        - POST
+        - PUT
+        - DELETE
+        - OPTIONS
+      headers:
+        - Accept
+        - Authorization
+        - Content-Type
+      credentials: true
+      max_age: 3600
   - name: correlation-id
     config:
       header_name: X-Request-Id
````

### `product-service/src/main/java/academy/digitallab/onlinestore/product/domain/model/Product.java`

````diff
@@ -14,22 +14,23 @@ public record Product(
         Double price,
         String status,
         LocalDate createdAt,
+        String imageUrl,
         Category category
 ) {
 
     public Product withId(Long newId) {
-        return new Product(newId, name, description, stock, price, status, createdAt, category);
+        return new Product(newId, name, description, stock, price, status, createdAt, imageUrl, category);
     }
 
     public Product withStatus(String newStatus) {
-        return new Product(id, name, description, stock, price, newStatus, createdAt, category);
+        return new Product(id, name, description, stock, price, newStatus, createdAt, imageUrl, category);
     }
 
     public Product withStock(Double newStock) {
-        return new Product(id, name, description, newStock, price, status, createdAt, category);
+        return new Product(id, name, description, newStock, price, status, createdAt, imageUrl, category);
     }
 
     public Product withCreatedAt(LocalDate date) {
-        return new Product(id, name, description, stock, price, status, date, category);
+        return new Product(id, name, description, stock, price, status, date, imageUrl, category);
     }
 }
````

### `product-service/src/main/java/academy/digitallab/onlinestore/product/domain/service/ProductService.java`

````diff
@@ -73,6 +73,7 @@ public class ProductService implements ProductUseCase {
                 product.price(),
                 "CREATED",
                 LocalDate.now(),
+                product.imageUrl(),
                 product.category());
         return productRepository.save(toCreate);
     }
@@ -89,6 +90,7 @@ public class ProductService implements ProductUseCase {
                 changes.price() != null ? changes.price() : current.price(),
                 current.status(),
                 current.createdAt(),
+                current.imageUrl(),
                 current.category());
         return productRepository.save(updated);
     }
````

### `product-service/src/main/java/academy/digitallab/onlinestore/product/infrastructure/adapter/in/web/WebMapper.java`

````diff
@@ -30,6 +30,7 @@ public class WebMapper {
                 product.price(),
                 product.status(),
                 product.createdAt(),
+                product.imageUrl(),
                 toResponse(product.category()));
     }
 
@@ -42,10 +43,11 @@ public class WebMapper {
                 request.price(),
                 null,
                 null,
+                request.imageUrl(),
                 new Category(request.categoryId(), null));
     }
 
     public Product toDomain(ProductUpdateRequest request) {
-        return new Product(null, request.name(), request.description(), null, request.price(), null, null, null);
+        return new Product(null, request.name(), request.description(), null, request.price(), null, null, null, null);
     }
 }
````

### `product-service/src/main/java/academy/digitallab/onlinestore/product/infrastructure/adapter/in/web/dto/ProductDtos.java`

````diff
@@ -20,6 +20,7 @@ public final class ProductDtos {
             String description,
             @NotNull @PositiveOrZero Double stock,
             @NotNull @PositiveOrZero Double price,
+            String imageUrl,
             @NotNull Long categoryId) {
     }
 
@@ -37,6 +38,7 @@ public final class ProductDtos {
             Double price,
             String status,
             LocalDate createdAt,
+            String imageUrl,
             CategoryResponse category) {
     }
 }
````

### `product-service/src/main/java/academy/digitallab/onlinestore/product/infrastructure/adapter/out/persistence/ProductPersistenceMapper.java`

````diff
@@ -39,6 +39,7 @@ public class ProductPersistenceMapper {
                 entity.getPrice(),
                 entity.getStatus(),
                 entity.getCreateAt(),
+                entity.getImageUrl(),
                 toDomain(entity.getCategory()));
     }
 
@@ -51,6 +52,7 @@ public class ProductPersistenceMapper {
         entity.setPrice(product.price());
         entity.setStatus(product.status());
         entity.setCreateAt(product.createdAt());
+        entity.setImageUrl(product.imageUrl());
         entity.setCategory(toEntity(product.category()));
         return entity;
     }
````

### `product-service/src/main/java/academy/digitallab/onlinestore/product/infrastructure/adapter/out/persistence/entity/ProductEntity.java`

````diff
@@ -32,6 +32,9 @@ public class ProductEntity {
     @Column(name = "create_at")
     private LocalDate createAt;
 
+    @Column(name = "image_url", length = 1000)
+    private String imageUrl;
+
     @ManyToOne(fetch = FetchType.EAGER)
     @JoinColumn(name = "category_id")
     private CategoryEntity category;
@@ -95,6 +98,14 @@ public class ProductEntity {
         this.createAt = createAt;
     }
 
+    public String getImageUrl() {
+        return imageUrl;
+    }
+
+    public void setImageUrl(String imageUrl) {
+        this.imageUrl = imageUrl;
+    }
+
     public CategoryEntity getCategory() {
         return category;
     }
````

### `product-service/src/main/java/academy/digitallab/onlinestore/product/infrastructure/config/SecurityConfig.java`

````diff
@@ -2,14 +2,18 @@ package academy.digitallab.onlinestore.product.infrastructure.config;
 
 import org.springframework.context.annotation.Bean;
 import org.springframework.context.annotation.Configuration;
+import org.springframework.http.HttpMethod;
 import org.springframework.security.config.Customizer;
 import org.springframework.security.config.annotation.web.builders.HttpSecurity;
 import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
 import org.springframework.security.web.SecurityFilterChain;
 
 /**
- * Ep. 11 — product-service como OAuth2 Resource Server: valida los JWT emitidos por el
- * Authorization Server (firma verificada vía JWKS). Actuator health/info quedan públicos.
+ * Ep. 11 — product-service como OAuth2 Resource Server (valida JWT por JWKS).
+ *
+ * <p>Como en una tienda online real, el <b>catálogo es público</b>: cualquier visitante puede
+ * navegar y buscar sin sesión (GET de productos y categorías). Las operaciones de escritura y el
+ * ajuste de stock exigen autenticación. El login solo se pide al pagar (en el frontend).
  */
 @Configuration
 @EnableWebSecurity
@@ -21,8 +25,14 @@ public class SecurityConfig {
                 .csrf(csrf -> csrf.disable())
                 .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))  // la consola H2 usa frames
                 .authorizeHttpRequests(auth -> auth
-                        .requestMatchers("/actuator/**").permitAll()  // dev: métricas/health públicas para Prometheus
+                        .requestMatchers("/actuator/**").permitAll()
                         .requestMatchers("/h2-console/**").permitAll()  // solo existe en el perfil local
+                        // El ajuste de stock (aunque sea GET) requiere autenticación.
+                        .requestMatchers(HttpMethod.GET, "/products/*/stock").authenticated()
+                        // Catálogo público: navegar y buscar sin sesión.
+                        .requestMatchers(HttpMethod.GET, "/products", "/products/**",
+                                "/categories", "/categories/**").permitAll()
+                        // Escrituras (crear/actualizar/borrar) requieren autenticación.
                         .anyRequest().authenticated())
                 .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()));
         return http.build();
````

### `product-service/src/main/resources/application.yml`

````diff
@@ -92,3 +92,16 @@ spring:
     username: ${SPRING_DATASOURCE_USERNAME:store}
     password: ${SPRING_DATASOURCE_PASSWORD:store}
     driver-class-name: org.postgresql.Driver
+
+---
+# Perfil de runtime en Docker: usa el CATÁLOGO real (593 productos) como semilla en vez de la
+# demo. Se activa junto con 'postgres' (SPRING_PROFILES_ACTIVE=postgres,docker). Se carga una
+# sola vez: los productos nuevos y el stock sobreviven a los reinicios. Los tests siguen
+# usando solo 'postgres' con la semilla demo (data.sql).
+spring:
+  config:
+    activate:
+      on-profile: docker
+  sql:
+    init:
+      data-locations: classpath:data-catalog.sql
````

### `product-service/src/main/resources/schema.sql`

````diff
@@ -12,9 +12,13 @@ CREATE TABLE IF NOT EXISTS tbl_products (
     price       DOUBLE PRECISION,
     status      VARCHAR(50),
     create_at   DATE,
+    image_url   VARCHAR(1000),
     category_id BIGINT REFERENCES tbl_categories (id)
 );
 
+-- Para bases ya existentes (volumen persistido): añade la columna si falta.
+ALTER TABLE tbl_products ADD COLUMN IF NOT EXISTS image_url VARCHAR(1000);
+
 -- Ep. 12 — eventos de la saga ya procesados: si Kafka repite uno, no se vuelve a descontar stock.
 CREATE TABLE IF NOT EXISTS processed_event (
     event_id     VARCHAR(36) PRIMARY KEY,
````

### `product-service/src/test/java/academy/digitallab/onlinestore/product/ProductSecurityWebTest.java`

````diff
@@ -9,11 +9,13 @@ import org.springframework.test.web.servlet.MockMvc;
 
 import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
 import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
+import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
 import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
 
 /**
- * Ep. 11 — verifica el Resource Server: sin JWT devuelve 401; con un JWT válido, 200.
- * Usa H2 (perfil local) y un JWT simulado (spring-security-test), sin Authorization Server real.
+ * Ep. 11 — política de seguridad de product-service (como una tienda online):
+ * el catálogo (GET) es público; las escrituras y el ajuste de stock exigen JWT.
+ * Usa H2 (perfil local) y JWT simulado (spring-security-test).
  */
 @SpringBootTest
 @AutoConfigureMockMvc
@@ -24,20 +26,29 @@ class ProductSecurityWebTest {
     MockMvc mockMvc;
 
     @Test
-    void productsRequireAuthentication() throws Exception {
-        mockMvc.perform(get("/products"))
-                .andExpect(status().isUnauthorized());
+    void catalogIsPublic() throws Exception {
+        mockMvc.perform(get("/products")).andExpect(status().isOk());
+        mockMvc.perform(get("/products/1")).andExpect(status().isOk());
+    }
+
+    @Test
+    void catalogAlsoWorksWithJwt() throws Exception {
+        mockMvc.perform(get("/products").with(jwt())).andExpect(status().isOk());
     }
 
     @Test
-    void productsAccessibleWithValidJwt() throws Exception {
-        mockMvc.perform(get("/products").with(jwt()))
-                .andExpect(status().isOk());
+    void writeRequiresAuthentication() throws Exception {
+        mockMvc.perform(post("/products")).andExpect(status().isUnauthorized());
+    }
+
+    @Test
+    void stockUpdateRequiresAuthentication() throws Exception {
+        mockMvc.perform(get("/products/1/stock").param("quantity", "1"))
+                .andExpect(status().isUnauthorized());
     }
 
     @Test
     void actuatorHealthIsPublic() throws Exception {
-        mockMvc.perform(get("/actuator/health"))
-                .andExpect(status().isOk());
+        mockMvc.perform(get("/actuator/health")).andExpect(status().isOk());
     }
 }
````

## Código nuevo

### `Makefile`

````makefile
# Atajos del curso (ep. 14). Requiere Docker y JDK 25 (para build/test).
COMPOSE_ALL = docker compose -f docker-compose.all.yml

.PHONY: build test up down logs ps token

## Compila y corre los tests (Testcontainers, requiere Docker)
build:
	./mvnw clean verify

test:
	./mvnw test

## Levanta TODO el sistema (microservicios + Kong + Kafka + observabilidad)
up:
	$(COMPOSE_ALL) up --build -d

down:
	$(COMPOSE_ALL) down -v

logs:
	$(COMPOSE_ALL) logs -f

ps:
	$(COMPOSE_ALL) ps

## Obtiene un token de servicio (client_credentials) del Authorization Server
token:
	@curl -s -u store-client:store-secret \
		-d grant_type=client_credentials -d scope=product.read \
		http://localhost:9000/oauth2/token
````

### `auth-server/src/main/java/academy/digitallab/onlinestore/authserver/web/LoginController.java`

````java
package academy.digitallab.onlinestore.authserver.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Sirve la página de login personalizada (estilo de la tienda). El POST /login lo procesa
 * Spring Security (UsernamePasswordAuthenticationFilter).
 */
@Controller
public class LoginController {

    @GetMapping("/login")
    public String login() {
        return "login";
    }
}
````

### `auth-server/src/main/resources/templates/login.html`

````html
<!doctype html>
<html lang="es" xmlns:th="http://www.thymeleaf.org">
<head>
  <meta charset="utf-8"/>
  <meta name="viewport" content="width=device-width, initial-scale=1"/>
  <title>Iniciar sesión · Online Store</title>
  <link rel="preconnect" href="https://fonts.googleapis.com"/>
  <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin/>
  <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700;800&display=swap" rel="stylesheet"/>
  <style>
    :root{
      --primary:#ff6600; --primary-600:#e55c00; --ink:#222; --muted:#666;
      --surface-2:#f5f5f5; --border:#e0e0e0; --sale:#e60012; --sale-050:#ffeaeb; --success:#008a00;
      --font:'Inter',system-ui,-apple-system,'Segoe UI',Roboto,sans-serif;
    }
    *{box-sizing:border-box;}
    body{margin:0;min-height:100vh;display:grid;place-items:center;background:var(--surface-2);
         font-family:var(--font);color:var(--ink);padding:1.25rem;}
    .card{width:100%;max-width:400px;background:#fff;border:1px solid var(--border);border-radius:16px;
          box-shadow:0 8px 24px rgba(0,0,0,.08);padding:2rem 1.9rem;}
    .brand{font-size:1.7rem;font-weight:800;color:var(--primary);letter-spacing:-.02em;text-align:center;margin:0 0 .25rem;}
    .brand span{color:var(--ink);}
    .sub{text-align:center;color:var(--muted);font-size:.9rem;margin:0 0 1.5rem;}
    label{display:block;font-size:.82rem;font-weight:700;color:var(--ink);margin:.9rem 0 .35rem;}
    input[type=text],input[type=password]{width:100%;font-family:var(--font);font-size:1rem;color:var(--ink);
      background:var(--surface-2);border:1px solid var(--border);border-radius:12px;padding:.75rem .9rem;}
    input:focus{outline:none;border-color:var(--primary);background:#fff;box-shadow:0 0 0 3px rgba(255,102,0,.12);}
    button{width:100%;margin-top:1.4rem;background:var(--primary);color:#fff;font-family:var(--font);font-weight:800;
      font-size:1rem;border:none;border-radius:22px;padding:.85rem;cursor:pointer;box-shadow:0 4px 12px rgba(255,102,0,.28);
      transition:background .15s ease, transform .1s ease;}
    button:hover{background:var(--primary-600);} button:active{transform:scale(.99);}
    .alert{border-radius:10px;padding:.7rem .85rem;font-size:.86rem;font-weight:600;margin-bottom:1rem;}
    .alert-error{background:var(--sale-050);color:var(--sale);}
    .alert-ok{background:#e7f6e7;color:var(--success);}
    .hint{margin-top:1.2rem;text-align:center;font-size:.8rem;color:var(--muted);}
    .hint code{background:var(--surface-2);border:1px solid var(--border);border-radius:6px;padding:.1rem .4rem;color:var(--ink);}
    .safe{margin-top:1rem;text-align:center;color:var(--muted);font-size:.78rem;}
  </style>
</head>
<body>
  <div class="card">
    <h1 class="brand">Online<span>Store</span></h1>
    <p class="sub">Inicia sesión para completar tu compra</p>

    <div th:if="${param.error}" class="alert alert-error">Usuario o contraseña incorrectos.</div>
    <div th:if="${param.logout}" class="alert alert-ok">Cerraste sesión correctamente.</div>

    <form th:action="@{/login}" method="post">
      <input type="hidden" th:name="${_csrf.parameterName}" th:value="${_csrf.token}"/>
      <label for="username">Usuario</label>
      <input type="text" id="username" name="username" autocomplete="username" autofocus required/>
      <label for="password">Contraseña</label>
      <input type="password" id="password" name="password" autocomplete="current-password" required/>
      <button type="submit">Iniciar sesión</button>
    </form>

    <p class="hint">Demo: <code>user</code> / <code>password</code></p>
    <p class="safe">🔒 Pago seguro · Garantía de devolución</p>
  </div>
</body>
</html>
````

### `data/README.md`

````markdown
# Datos del catálogo (para alumnos)

Aquí están los archivos del catálogo de productos (593 ítems de TI/Computación). **No necesitas el Excel.**

> ✅ **Con `make up` el catálogo se carga AUTOMÁTICAMENTE y de forma permanente.** product-service
> arranca con el perfil `docker` y usa `data-catalog.sql` como semilla (sobrevive reinicios). Solo usa
> los comandos de abajo si quieres cargarlo **manualmente** en otra BD o recargarlo.

| Archivo | Para qué |
|---|---|
| **`catalog_import.sql`** | Script de carga directo a PostgreSQL (recomendado). |
| **`catalog.json`** | Mismos datos en JSON (por si cargas vía API o para inspeccionar). |
| `temu_productos_TI_computacion_593.xlsx` | Fuente original (no la necesitas para cargar). |

## Cargar el catálogo (opción recomendada: SQL)

Con el stack levantado (`make up`), desde la raíz del repo:

```bash
PG=$(docker ps --format '{{.Names}}' | grep postgres | head -1)
docker exec -i "$PG" psql -U store -d productdb -v ON_ERROR_STOP=1 < data/catalog_import.sql

# verificar cuántos productos quedaron
docker exec -i "$PG" psql -U store -d productdb -tAc "SELECT count(*) FROM tbl_products;"
```

Luego abre la tienda (http://localhost:4200) y verás el catálogo cargado.

> ⚠️ El script **borra los productos y categorías actuales** y carga los 593 del catálogo, con su stock inicial.

## Permanencia
En Docker (`make up`), product-service usa el perfil `postgres,docker` y carga `data-catalog.sql`
(este mismo catálogo) solo en el primer arranque → los productos nuevos y el stock **se conservan** al
reiniciar. Para volver al catálogo original, usa `make down` (borra los datos) y `make up`. La semilla demo de 3 productos solo se usa
en los tests y en el perfil `local` (H2).

## ¿Cómo se generaron estos archivos?
Con el generador `scripts/catalog/generate_catalog_sql.py` (lee el Excel y produce el SQL y el JSON).
Los alumnos normalmente **no** ejecutan el generador; solo usan `catalog_import.sql` / `catalog.json`.
````

### `data/catalog.json`

Tiene 7118 líneas. Para verlo completo:

```bash
git show t2_episodio_09_final:data/catalog.json
```

### `data/catalog_import.sql`

Tiene 605 líneas. Para verlo completo:

```bash
git show t2_episodio_09_final:data/catalog_import.sql
```

### `data/temu_productos_TI_computacion_593.xlsx`

Archivo binario. Está en la rama final.

### `docker-compose.all.yml`

````yaml
# Ep. 14 — Todo el sistema con un solo comando:
#   docker compose -f docker-compose.all.yml up --build -d
# Combina, vía 'include', el stack base (Postgres, Auth Server, Kafka, microservicios) con
# el gateway (Kong) y la observabilidad (Jaeger, Prometheus, Grafana).
include:
  - docker-compose.yml
  - docker-compose.kong.yml
  - docker-compose.observability.yml
````

### `docs/PLAN-IMPLEMENTACION.md`

Tiene 187 líneas. Para verlo completo:

```bash
git show t2_episodio_09_final:docs/PLAN-IMPLEMENTACION.md
```

### `docs/TDD-vs-TESTCONTAINERS.md`

Tiene 165 líneas. Para verlo completo:

```bash
git show t2_episodio_09_final:docs/TDD-vs-TESTCONTAINERS.md
```

### `product-service/src/main/resources/data-catalog.sql`

Tiene 610 líneas. Para verlo completo:

```bash
git show t2_episodio_09_final:product-service/src/main/resources/data-catalog.sql
```

### `scripts/catalog/README.md`

````markdown
# Carga del catálogo (Excel → base de datos)

Genera y carga el catálogo de productos (593 ítems de TI/Computación) desde el Excel de Temu
hacia la base de datos de **product-service** (`productdb`).

## Camino elegido: SQL (por qué)

Para datos **estáticos y masivos** de catálogo, un **script SQL** es el mejor camino:
- Carga en **una sola transacción**, rápida y atómica.
- **No requiere autenticación** ni levantar la app (va directo a PostgreSQL).
- **Reproducible y revisable** (queda en el repo).

Alternativa **JSON + API REST** (`POST /products`): pasaría por las reglas de dominio/validación,
pero exige **login (JWT)**, **593 llamadas** y es más lento. Útil para importaciones incrementales
con validación de negocio. Por eso se genera también `catalog.json` (por si se usa ese camino).

## Archivos

Los artefactos que usan los alumnos viven en **`data/`** (no aquí):

| Archivo | Qué es |
|---|---|
| `scripts/catalog/generate_catalog_sql.py` | Generador: lee el `.xlsx` (stdlib, sin dependencias) y produce el SQL y el JSON en `data/`. |
| `data/catalog_import.sql` | **Script de carga** (categorías + 593 productos) para PostgreSQL/H2. |
| `data/catalog.json` | Mismos datos en JSON (camino alternativo vía API). |
| `data/temu_productos_TI_computacion_593.xlsx` | Fuente (hoja `Productos`). |

## Mapeo al esquema de `tbl_products`

| Columna Excel | Campo | Nota |
|---|---|---|
| Título | `name` | recortado a 255 |
| Título | `description` | recortado a 1000 |
| Precio USD | `price` | |
| — | `stock` | por defecto **100** (el Excel no trae stock) |
| — | `status` | `CREATED` |
| — | `create_at` | `CURRENT_DATE` |
| Categoría | `category_id` | se crea si no existe; se referencia por nombre |

> Extras del Excel (imagen, rating, precio lista, descuento, Goods ID) **no** caben en el esquema
> actual; se conservan en `catalog.json`. Ver "Paso 2 sugerido".

## Regenerar el SQL/JSON

El generador escribe por defecto en `data/`:
```bash
python3 scripts/catalog/generate_catalog_sql.py
# (opcional) fuente y salida explícitas:
# python3 scripts/catalog/generate_catalog_sql.py data/temu_productos_TI_computacion_593.xlsx data
```

## Cargar en la base de datos (PostgreSQL)

Con el stack levantado (`make up`), desde la raíz del repo:
```bash
PG=$(docker ps --format '{{.Names}}' | grep postgres | head -1)
docker exec -i "$PG" psql -U store -d productdb -v ON_ERROR_STOP=1 < data/catalog_import.sql
# verificar
docker exec -i "$PG" psql -U store -d productdb -tAc "SELECT count(*) FROM tbl_products;"
```
Validado con `ROLLBACK`: inserta 593 productos sin errores.

## Permanencia (resuelto)

El catálogo queda **permanente automáticamente**: el generador escribe además
`product-service/src/main/resources/data-catalog.sql`. En Docker, product-service arranca
con el perfil **`postgres,docker`** (`SPRING_PROFILES_ACTIVE`), que fija
`spring.sql.init.data-locations=classpath:data-catalog.sql` → carga el catálogo en el primer
arranque. En los siguientes no toca nada: los productos nuevos y el stock se conservan. Para volver al catálogo
original, borra los volúmenes (`make down`) o ejecuta `data/catalog_import.sql`.

- **Tests y perfil `local` (H2):** siguen usando la semilla demo (`data.sql`, 3 productos). Los tests
  (`ProductServiceIntegrationTest`) esperan esos 3.
- **Regenerar** el catálogo actualiza a la vez `data/*` y `data-catalog.sql`; hay que reconstruir la
  imagen de product-service para que tome el nuevo `data-catalog.sql`, y borrar los volúmenes para que se cargue.

Para un catálogo más rico (imagen, rating, precio lista, descuento), habría que **extender el esquema y
el dominio** de product-service con esos campos — es una mejora aparte (los datos ya están en el JSON).
````

### `scripts/catalog/generate_catalog_sql.py`

Tiene 208 líneas. Para verlo completo:

```bash
git show t2_episodio_09_final:scripts/catalog/generate_catalog_sql.py
```

## Probar

```bash
make up
make ps
curl http://localhost:8000/products                # sin token: el catálogo es público
make token
open http://localhost:9000/login                   # user / password
make down
```

Resultado esperado: 593 productos sin iniciar sesión. Las facturas y los clientes siguen respondiendo `401` sin token. Los
tests quedan en 17.
