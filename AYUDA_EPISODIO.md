# T2 · 6 — Seguridad con OAuth2 y JWT

- Rama base: `t2_episodio_06_base`
- Rama final: `t2_episodio_06_final`

## Objetivo

Añadir `auth-server`, que emite tokens JWT con Spring Authorization Server. Los tres servicios los validan como resource
servers y Shopping reenvía el token cuando llama a Product y Customer.

> Los comentarios `Ep. N` del código usan la numeración original del curso, que no coincide con la de los videos.

## Cómo usar

```bash
git checkout t2_episodio_06_base                    # el proyecto al empezar el video
git diff t2_episodio_06_base..t2_episodio_06_final                # todo lo que cambia
git checkout t2_episodio_06_final                   # el proyecto al terminar
```

## Archivos

| Estado | Archivo | Añadidas | Quitadas |
| --- | --- | ---: | ---: |
| nuevo | `auth-server/Dockerfile` | 21 | 0 |
| nuevo | `auth-server/pom.xml` | 48 | 0 |
| nuevo | `auth-server/src/main/java/academy/digitallab/onlinestore/authserver/AuthServerApplication.java` | 16 | 0 |
| nuevo | `auth-server/src/main/java/academy/digitallab/onlinestore/authserver/config/AuthorizationServerConfig.java` | 139 | 0 |
| nuevo | `auth-server/src/main/resources/application.yml` | 21 | 0 |
| modificado | `customer-service/Dockerfile` | 1 | 0 |
| modificado | `customer-service/pom.xml` | 4 | 0 |
| nuevo | `customer-service/src/main/java/academy/digitallab/onlinestore/customer/infrastructure/config/SecurityConfig.java` | 29 | 0 |
| modificado | `customer-service/src/main/resources/application.yml` | 6 | 0 |
| modificado | `docker-compose.yml` | 26 | 2 |
| modificado | `pom.xml` | 1 | 0 |
| modificado | `product-service/Dockerfile` | 1 | 0 |
| modificado | `product-service/pom.xml` | 15 | 1 |
| nuevo | `product-service/src/main/java/academy/digitallab/onlinestore/product/infrastructure/config/SecurityConfig.java` | 30 | 0 |
| modificado | `product-service/src/main/resources/application.yml` | 6 | 0 |
| nuevo | `product-service/src/test/java/academy/digitallab/onlinestore/product/ProductSecurityWebTest.java` | 43 | 0 |
| modificado | `shopping-service/Dockerfile` | 1 | 0 |
| modificado | `shopping-service/pom.xml` | 5 | 1 |
| nuevo | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/config/BearerTokenRelayInterceptor.java` | 29 | 0 |
| modificado | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/config/HttpClientConfig.java` | 1 | 0 |
| nuevo | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/config/SecurityConfig.java` | 29 | 0 |
| modificado | `shopping-service/src/main/resources/application.yml` | 6 | 0 |

## Código que se modifica

### `customer-service/Dockerfile`

````diff
@@ -4,6 +4,7 @@ WORKDIR /workspace
 
 COPY .mvn .mvn
 COPY mvnw pom.xml ./
+COPY auth-server/pom.xml auth-server/pom.xml
 COPY product-service/pom.xml product-service/pom.xml
 COPY customer-service/pom.xml customer-service/pom.xml
 COPY shopping-service/pom.xml shopping-service/pom.xml
````

### `customer-service/pom.xml`

````diff
@@ -47,7 +47,11 @@
             <groupId>io.opentelemetry</groupId>
             <artifactId>opentelemetry-exporter-otlp</artifactId>
         </dependency>
+<!-- Ep. 11: validación de JWT como OAuth2 Resource Server -->
         <dependency>
+            <groupId>org.springframework.boot</groupId>
+            <artifactId>spring-boot-starter-oauth2-resource-server</artifactId>
+        </dependency>        <dependency>
             <groupId>com.h2database</groupId>
             <artifactId>h2</artifactId>
             <scope>runtime</scope>
````

### `customer-service/src/main/resources/application.yml`

````diff
@@ -6,6 +6,12 @@ spring:
       enabled: true
   profiles:
     active: local
+  # Ep. 11: Resource Server — validación de JWT por JWKS del Authorization Server
+  security:
+    oauth2:
+      resourceserver:
+        jwt:
+          jwk-set-uri: ${AUTH_JWK_SET_URI:http://localhost:9000/oauth2/jwks}
   jpa:
     hibernate:
       ddl-auto: none
````

### `docker-compose.yml`

````diff
@@ -1,5 +1,7 @@
-# Docker Compose del stack: PostgreSQL + los 3 microservicios. Descubrimiento por DNS de Docker
-# (sin Eureka). Configuración 12-Factor por variables de entorno.
+# Docker Compose del stack (núcleo + seguridad):
+# PostgreSQL + Authorization Server + los 3 microservicios. Descubrimiento por DNS de Docker
+# (sin Eureka). Configuración 12-Factor por variables de entorno. Los servicios validan JWT
+# emitidos por el auth-server (ep. 11).
 services:
 
   postgres:
@@ -19,6 +21,19 @@ services:
       timeout: 3s
       retries: 10
 
+  auth-server:
+    build:
+      context: .
+      dockerfile: auth-server/Dockerfile
+    ports:
+      - "9000:9000"
+    healthcheck:
+      # La imagen JRE no trae curl ni wget: bash abre la conexión y comprueba que responde 200
+      test: ["CMD", "bash", "-c", "exec 3<>/dev/tcp/localhost/9000 && printf 'GET /oauth2/jwks HTTP/1.0\\r\\nHost: localhost\\r\\n\\r\\n' >&3 && head -1 <&3 | grep -q ' 200'"]
+      interval: 10s
+      timeout: 5s
+      retries: 10
+
   product-service:
     build:
       context: .
@@ -28,11 +43,14 @@ services:
       SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/productdb
       SPRING_DATASOURCE_USERNAME: store
       SPRING_DATASOURCE_PASSWORD: store
+      AUTH_JWK_SET_URI: http://auth-server:9000/oauth2/jwks
     ports:
       - "8091:8091"
     depends_on:
       postgres:
         condition: service_healthy
+      auth-server:
+        condition: service_started
 
   customer-service:
     build:
@@ -43,11 +61,14 @@ services:
       SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/customerdb
       SPRING_DATASOURCE_USERNAME: store
       SPRING_DATASOURCE_PASSWORD: store
+      AUTH_JWK_SET_URI: http://auth-server:9000/oauth2/jwks
     ports:
       - "8092:8092"
     depends_on:
       postgres:
         condition: service_healthy
+      auth-server:
+        condition: service_started
 
   shopping-service:
     build:
@@ -58,6 +79,7 @@ services:
       SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/shoppingdb
       SPRING_DATASOURCE_USERNAME: store
       SPRING_DATASOURCE_PASSWORD: store
+      AUTH_JWK_SET_URI: http://auth-server:9000/oauth2/jwks
       # Descubrimiento por DNS de Docker: nombres de servicio como host
       CLIENTS_PRODUCT_URL: http://product-service:8091
       CLIENTS_CUSTOMER_URL: http://customer-service:8092
@@ -66,6 +88,8 @@ services:
     depends_on:
       postgres:
         condition: service_healthy
+      auth-server:
+        condition: service_started
       product-service:
         condition: service_started
       customer-service:
````

### `pom.xml`

````diff
@@ -20,6 +20,7 @@
     <description>Microservicios Modernos con Spring Boot 4 y Java 25 — Digital Lab Academy (tienda online)</description>
 
     <modules>
+        <module>auth-server</module>
         <module>product-service</module>
         <module>customer-service</module>
         <module>shopping-service</module>
````

### `product-service/Dockerfile`

````diff
@@ -5,6 +5,7 @@ WORKDIR /workspace
 # Copia del wrapper y POMs para cachear dependencias
 COPY .mvn .mvn
 COPY mvnw pom.xml ./
+COPY auth-server/pom.xml auth-server/pom.xml
 COPY product-service/pom.xml product-service/pom.xml
 COPY customer-service/pom.xml customer-service/pom.xml
 COPY shopping-service/pom.xml shopping-service/pom.xml
````

### `product-service/pom.xml`

````diff
@@ -47,7 +47,11 @@
             <groupId>io.opentelemetry</groupId>
             <artifactId>opentelemetry-exporter-otlp</artifactId>
         </dependency>
-
+<!-- Ep. 11: validación de JWT como OAuth2 Resource Server -->
+        <dependency>
+            <groupId>org.springframework.boot</groupId>
+            <artifactId>spring-boot-starter-oauth2-resource-server</artifactId>
+        </dependency>
 
         <dependency>
             <groupId>com.h2database</groupId>
@@ -71,6 +75,16 @@
             <artifactId>spring-boot-starter-test</artifactId>
             <scope>test</scope>
         </dependency>
+        <dependency>
+            <groupId>org.springframework.security</groupId>
+            <artifactId>spring-security-test</artifactId>
+            <scope>test</scope>
+        </dependency>
+        <dependency>
+            <groupId>org.springframework.boot</groupId>
+            <artifactId>spring-boot-webmvc-test</artifactId>
+            <scope>test</scope>
+        </dependency>
         <dependency>
             <groupId>org.springframework.boot</groupId>
             <artifactId>spring-boot-testcontainers</artifactId>
````

### `product-service/src/main/resources/application.yml`

````diff
@@ -8,6 +8,12 @@ spring:
   # Perfil por defecto: local (H2). En Docker se activa 'postgres' vía SPRING_PROFILES_ACTIVE
   profiles:
     active: local
+  # Ep. 11: Resource Server — validación de JWT por JWKS del Authorization Server
+  security:
+    oauth2:
+      resourceserver:
+        jwt:
+          jwk-set-uri: ${AUTH_JWK_SET_URI:http://localhost:9000/oauth2/jwks}
   jpa:
     hibernate:
       ddl-auto: none
````

### `shopping-service/Dockerfile`

````diff
@@ -4,6 +4,7 @@ WORKDIR /workspace
 
 COPY .mvn .mvn
 COPY mvnw pom.xml ./
+COPY auth-server/pom.xml auth-server/pom.xml
 COPY product-service/pom.xml product-service/pom.xml
 COPY customer-service/pom.xml customer-service/pom.xml
 COPY shopping-service/pom.xml shopping-service/pom.xml
````

### `shopping-service/pom.xml`

````diff
@@ -47,7 +47,11 @@
             <groupId>io.opentelemetry</groupId>
             <artifactId>opentelemetry-exporter-otlp</artifactId>
         </dependency>
-        <!-- Ep. 8: Resilience4j (circuit breaker, retry, timeout, fallback) -->
+<!-- Ep. 11: validación de JWT como OAuth2 Resource Server -->
+        <dependency>
+            <groupId>org.springframework.boot</groupId>
+            <artifactId>spring-boot-starter-oauth2-resource-server</artifactId>
+        </dependency>        <!-- Ep. 8: Resilience4j (circuit breaker, retry, timeout, fallback) -->
         <dependency>
             <groupId>io.github.resilience4j</groupId>
             <artifactId>resilience4j-spring-boot4</artifactId>
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/config/HttpClientConfig.java`

````diff
@@ -46,6 +46,7 @@ public class HttpClientConfig {
                 .baseUrl(baseUrl)
                 .requestFactory(requestFactory)
                 .observationRegistry(observationRegistry)
+                .requestInterceptor(new BearerTokenRelayInterceptor())
                 .build();
         return HttpServiceProxyFactory.builderFor(RestClientAdapter.create(restClient))
                 .build()
````

### `shopping-service/src/main/resources/application.yml`

````diff
@@ -6,6 +6,12 @@ spring:
       enabled: true
   profiles:
     active: local
+  # Ep. 11: Resource Server — validación de JWT por JWKS del Authorization Server
+  security:
+    oauth2:
+      resourceserver:
+        jwt:
+          jwk-set-uri: ${AUTH_JWK_SET_URI:http://localhost:9000/oauth2/jwks}
   jpa:
     hibernate:
       ddl-auto: none
````

## Código nuevo

### `auth-server/Dockerfile`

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
RUN --mount=type=cache,target=/root/.m2 chmod +x mvnw && ./mvnw -q -pl auth-server -am dependency:go-offline -DskipTests || true

COPY auth-server/src auth-server/src
RUN --mount=type=cache,target=/root/.m2 ./mvnw -q -pl auth-server -am clean package -DskipTests

# ---------- runtime stage ----------
FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /workspace/auth-server/target/*.jar app.jar
EXPOSE 9000
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
````

### `auth-server/pom.xml`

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

    <artifactId>auth-server</artifactId>
    <name>auth-server</name>
    <description>Spring Authorization Server — emisor de tokens JWT (OAuth2)</description>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-oauth2-authorization-server</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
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

### `auth-server/src/main/java/academy/digitallab/onlinestore/authserver/AuthServerApplication.java`

````java
package academy.digitallab.onlinestore.authserver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Authorization Server del curso (ep. 11). Emite tokens JWT (OAuth2) para el acceso a los
 * microservicios. Sustituye a Keycloak: se usa Spring Authorization Server.
 */
@SpringBootApplication
public class AuthServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthServerApplication.class, args);
    }
}
````

### `auth-server/src/main/java/academy/digitallab/onlinestore/authserver/config/AuthorizationServerConfig.java`

````java
package academy.digitallab.onlinestore.authserver.config;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.authorization.client.InMemoryRegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.config.annotation.web.configuration.OAuth2AuthorizationServerConfiguration;
import org.springframework.security.config.annotation.web.configurers.oauth2.server.authorization.OAuth2AuthorizationServerConfigurer;
import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.UUID;

/**
 * Configuración del Authorization Server (ep. 11).
 *
 * <p>Registra un cliente para servicio-a-servicio (client_credentials) y para el flujo
 * authorization_code, genera la clave RSA de firma y expone JWKS/OIDC. Los microservicios
 * validan los JWT emitidos aquí como Resource Servers.
 */
@Configuration
public class AuthorizationServerConfig {

    /** Cadena de seguridad de los endpoints del Authorization Server (/oauth2/**). */
    @Bean
    @Order(1)
    public SecurityFilterChain authorizationServerSecurityFilterChain(HttpSecurity http) throws Exception {
        OAuth2AuthorizationServerConfigurer authorizationServer = new OAuth2AuthorizationServerConfigurer();
        http
                .securityMatcher(authorizationServer.getEndpointsMatcher())
                .with(authorizationServer, server -> server.oidc(Customizer.withDefaults()))
                .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
                .csrf(csrf -> csrf.ignoringRequestMatchers(authorizationServer.getEndpointsMatcher()))
                .exceptionHandling(e -> e.authenticationEntryPoint(
                        new LoginUrlAuthenticationEntryPoint("/login")));
        return http.build();
    }

    /** Cadena de seguridad por defecto (login de formulario para authorization_code). */
    @Bean
    @Order(2)
    public SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/actuator/health/**").permitAll()
                        .anyRequest().authenticated())
                .formLogin(Customizer.withDefaults());
        return http.build();
    }

    /** Usuario de demo para el flujo authorization_code. */
    @Bean
    public UserDetailsService userDetailsService() {
        UserDetails user = User.withUsername("user")
                .password("{noop}password")
                .roles("USER")
                .build();
        return new InMemoryUserDetailsManager(user);
    }

    /** Cliente registrado: client_credentials (servicio-a-servicio) y authorization_code. */
    @Bean
    public RegisteredClientRepository registeredClientRepository() {
        RegisteredClient storeClient = RegisteredClient.withId(UUID.randomUUID().toString())
                .clientId("store-client")
                .clientSecret("{noop}store-secret")
                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                .authorizationGrantType(AuthorizationGrantType.CLIENT_CREDENTIALS)
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN)
                .redirectUri("http://127.0.0.1:8080/login/oauth2/code/store-client")
                .redirectUri("https://oidcdebugger.com/debug")
                .scope("openid")
                .scope("profile")
                .scope("product.read")
                .scope("customer.read")
                .scope("invoice.read")
                .scope("invoice.write")
                .clientSettings(ClientSettings.builder().requireAuthorizationConsent(false).build())
                .build();
        return new InMemoryRegisteredClientRepository(storeClient);
    }

    /** Fuente de claves JWK (RSA) para firmar los tokens. */
    @Bean
    public JWKSource<SecurityContext> jwkSource() {
        KeyPair keyPair = generateRsaKey();
        RSAPublicKey publicKey = (RSAPublicKey) keyPair.getPublic();
        RSAPrivateKey privateKey = (RSAPrivateKey) keyPair.getPrivate();
        RSAKey rsaKey = new RSAKey.Builder(publicKey)
                .privateKey(privateKey)
                .keyID(UUID.randomUUID().toString())
                .build();
        JWKSet jwkSet = new JWKSet(rsaKey);
        return new ImmutableJWKSet<>(jwkSet);
    }

    @Bean
    public JwtDecoder jwtDecoder(JWKSource<SecurityContext> jwkSource) {
        return OAuth2AuthorizationServerConfiguration.jwtDecoder(jwkSource);
    }

    @Bean
    public AuthorizationServerSettings authorizationServerSettings() {
        return AuthorizationServerSettings.builder().build();
    }

    private static KeyPair generateRsaKey() {
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
            generator.initialize(2048);
            return generator.generateKeyPair();
        } catch (Exception ex) {
            throw new IllegalStateException("No se pudo generar la clave RSA", ex);
        }
    }
}
````

### `auth-server/src/main/resources/application.yml`

````yaml
spring:
  application:
    name: auth-server
  threads:
    virtual:
      enabled: true

server:
  port: 9000

# El issuer se resuelve automáticamente; en Docker se fija por variable de entorno para
# que los claims 'iss' y las URLs de metadatos usen el host correcto.
management:
  endpoints:
    web:
      exposure:
        include: health,info
  endpoint:
    health:
      probes:
        enabled: true
````

### `customer-service/src/main/java/academy/digitallab/onlinestore/customer/infrastructure/config/SecurityConfig.java`

````java
package academy.digitallab.onlinestore.customer.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Ep. 11 — customer-service como OAuth2 Resource Server (validación de JWT vía JWKS).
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
                        .requestMatchers("/actuator/**").permitAll()  // dev: health y métricas públicas
                        .requestMatchers("/h2-console/**").permitAll()  // solo existe en el perfil local
                        .anyRequest().authenticated())
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()));
        return http.build();
    }
}
````

### `product-service/src/main/java/academy/digitallab/onlinestore/product/infrastructure/config/SecurityConfig.java`

````java
package academy.digitallab.onlinestore.product.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Ep. 11 — product-service como OAuth2 Resource Server: valida los JWT emitidos por el
 * Authorization Server (firma verificada vía JWKS). Actuator health/info quedan públicos.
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
                        .requestMatchers("/actuator/**").permitAll()  // dev: health y métricas públicas
                        .requestMatchers("/h2-console/**").permitAll()  // solo existe en el perfil local
                        .anyRequest().authenticated())
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()));
        return http.build();
    }
}
````

### `product-service/src/test/java/academy/digitallab/onlinestore/product/ProductSecurityWebTest.java`

````java
package academy.digitallab.onlinestore.product;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Ep. 11 — verifica el Resource Server: sin JWT devuelve 401; con un JWT válido, 200.
 * Usa H2 (perfil local) y un JWT simulado (spring-security-test), sin Authorization Server real.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("local")
class ProductSecurityWebTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    void productsRequireAuthentication() throws Exception {
        mockMvc.perform(get("/products"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void productsAccessibleWithValidJwt() throws Exception {
        mockMvc.perform(get("/products").with(jwt()))
                .andExpect(status().isOk());
    }

    @Test
    void actuatorHealthIsPublic() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk());
    }
}
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/config/BearerTokenRelayInterceptor.java`

````java
package academy.digitallab.onlinestore.shopping.infrastructure.config;

import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.io.IOException;

/**
 * Ep. 11 — relay del token: propaga el JWT del request entrante a las llamadas salientes
 * hacia product-service y customer-service (que también son Resource Servers). Así el flujo
 * de compra mantiene la identidad de extremo a extremo.
 */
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

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/config/SecurityConfig.java`

````java
package academy.digitallab.onlinestore.shopping.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Ep. 11 — shopping-service como OAuth2 Resource Server (validación de JWT vía JWKS).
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
                        .requestMatchers("/actuator/**").permitAll()  // dev: health y métricas públicas
                        .requestMatchers("/h2-console/**").permitAll()  // solo existe en el perfil local
                        .anyRequest().authenticated())
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()));
        return http.build();
    }
}
````

## Probar

```bash
docker compose -f docker-compose.yml -f docker-compose.kong.yml -f docker-compose.observability.yml up --build -d
curl -i http://localhost:8000/products             # sin token

TOKEN=$(curl -s -u store-client:store-secret -d grant_type=client_credentials \
  http://localhost:9000/oauth2/token | sed 's/.*"access_token":"\([^"]*\)".*/\1/')
curl -H "Authorization: Bearer $TOKEN" http://localhost:8000/products
curl -H "Authorization: Bearer $TOKEN" http://localhost:8000/invoices/1
docker compose -f docker-compose.yml -f docker-compose.kong.yml -f docker-compose.observability.yml down -v
```

Resultado esperado: `401` sin token. Con token, los 3 productos y la factura con cliente y productos, lo que confirma que el
token se reenvía. Los tests quedan en 12.
