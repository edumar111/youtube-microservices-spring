# Especial — Asistente de compras con Spring AI

- Rama base: `especial_ia_base`
- Rama final: `especial_ia_final`

## Objetivo

Añadir `assistant`, que combina Claude con herramientas que consultan el catálogo real y las ofrece también por MCP. Kong lo
publica en `/assistant`. Sin clave de Anthropic arranca igual y responde que está desactivado.

> Los comentarios `Ep. N` del código usan la numeración original del curso, que no coincide con la de los videos.

## Cómo usar

```bash
git checkout especial_ia_base                    # el proyecto al empezar el video
git diff especial_ia_base..especial_ia_final                # todo lo que cambia
git checkout especial_ia_final                   # el proyecto al terminar
```

## Archivos

| Estado | Archivo | Añadidas | Quitadas |
| --- | --- | ---: | ---: |
| nuevo | `.env.example` | 14 | 0 |
| modificado | `.gitignore` | 3 | 0 |
| modificado | `README.md` | 25 | 8 |
| nuevo | `assistant/Dockerfile` | 22 | 0 |
| nuevo | `assistant/pom.xml` | 71 | 0 |
| nuevo | `assistant/src/main/java/academy/digitallab/onlinestore/assistant/AssistantApplication.java` | 17 | 0 |
| nuevo | `assistant/src/main/java/academy/digitallab/onlinestore/assistant/AssistantConfig.java` | 22 | 0 |
| nuevo | `assistant/src/main/java/academy/digitallab/onlinestore/assistant/AssistantController.java` | 52 | 0 |
| nuevo | `assistant/src/main/java/academy/digitallab/onlinestore/assistant/AssistantDisabledController.java` | 30 | 0 |
| nuevo | `assistant/src/main/java/academy/digitallab/onlinestore/assistant/LlmToggleEnvironmentPostProcessor.java` | 26 | 0 |
| nuevo | `assistant/src/main/java/academy/digitallab/onlinestore/assistant/ProductTools.java` | 84 | 0 |
| nuevo | `assistant/src/main/resources/META-INF/spring.factories` | 2 | 0 |
| nuevo | `assistant/src/main/resources/application.yml` | 39 | 0 |
| nuevo | `assistant/src/test/java/academy/digitallab/onlinestore/assistant/ProductToolsTest.java` | 50 | 0 |
| modificado | `auth-server/Dockerfile` | 1 | 0 |
| modificado | `customer-service/Dockerfile` | 1 | 0 |
| nuevo | `docker-compose.assistant.yml` | 20 | 0 |
| modificado | `docker-compose.kong.yml` | 2 | 0 |
| nuevo | `docs/EP15-ASISTENTE-SPRING-AI.md` | 371 | 0 |
| modificado | `kong/kong.yml` | 10 | 0 |
| modificado | `pom.xml` | 1 | 0 |
| modificado | `product-service/Dockerfile` | 1 | 0 |
| modificado | `shopping-service/Dockerfile` | 1 | 0 |

## Código que se modifica

### `.gitignore`

````diff
@@ -23,3 +23,6 @@ target/
 
 # Build helpers descargados por el wrapper
 .mvn/wrapper/maven-wrapper.jar
+
+# Variables de entorno locales (secretos)
+.env
````

### `README.md`

````diff
@@ -1,14 +1,15 @@
 # youtube-microservices-spring
 
 Código del curso **"Microservicios Modernos con Spring Boot 4 y Java 25"** — Digital Lab Academy (Eduardo Marchena).
-Tienda online (product · customer · shopping) con arquitectura hexagonal y un **frontend Angular**.
+Tienda online (product · customer · shopping) con arquitectura hexagonal, más un **asistente IA** (Spring AI)
+y un **frontend Angular**.
 
 - **Backend (este repo):** https://github.com/edumar111/youtube-microservices-spring
 - **Frontend (Angular):** https://github.com/edumar111/youtube-frontend-angular
 
 **Stack:** Java 25 · Spring Boot 4.0.x · Maven · PostgreSQL · Docker/Compose · Testcontainers ·
 Resilience4j · Kong · OpenTelemetry (Jaeger) · Spring Authorization Server · Kafka (Saga/Outbox) ·
-Prometheus/Grafana · Angular 22.
+Prometheus/Grafana · Spring AI (Claude + MCP) · Angular 22.
 
 ---
 
@@ -30,7 +31,18 @@ make ps          # ver estado
 ```
 > Primera vez: construye las imágenes (compila cada servicio dentro de su contenedor), tarda varios minutos.
 
-### 2) Frontend (Angular)
+### 2) Asistente IA (opcional — ep. 15)
+El asistente (Spring AI + Claude) es un **extra** que necesita una API key. Configúralo con un `.env`:
+```bash
+cp .env.example .env
+# edita .env:  LLM_ENABLED=true   LLM_MODEL=claude-haiku-4-5   ANTHROPIC_API_KEY=sk-ant-...
+docker compose -f docker-compose.all.yml -f docker-compose.assistant.yml up --build -d assistant
+```
+- `LLM_ENABLED=false` (por defecto) → el asistente arranca **sin clave** y el chat responde "desactivado".
+- `LLM_MODEL` → modelo de Anthropic; **Haiku es el más económico**.
+- El `.env` va en la raíz de este repo y **no se sube** (está en `.gitignore`).
+
+### 3) Frontend (Angular)
 En **otra terminal**, clona/entra al repo del frontend y arráncalo:
 ```bash
 git clone https://github.com/edumar111/youtube-frontend-angular
@@ -40,18 +52,19 @@ npm install
 npm start                 # http://localhost:4200
 ```
 
-### 3) Probar la tienda
+### 4) Probar la tienda
 Abre **http://localhost:4200**:
 1. **Navega y busca** el catálogo y **agrega al carrito** — todo **anónimo** (sin login).
 2. Pulsa **"Ir a pagar"** → te pedirá **iniciar sesión** (login estilizado del Authorization Server).
 3. Tras pagar verás la factura pasar de **PENDING → CONFIRMED** (saga con Kafka).
+4. Si activaste el asistente, usa la **burbuja de chat** (abajo a la derecha) para preguntar por el catálogo.
 
 **Credenciales de demo:** usuario `user` · contraseña `password`.
 
-### 4) Apagar todo
+### 5) Apagar todo
 ```bash
-# backend
-make down
+# backend (+ asistente si lo levantaste)
+docker compose -f docker-compose.all.yml -f docker-compose.assistant.yml down -v
 # frontend: Ctrl+C en la terminal de 'npm start'
 ```
 
@@ -68,6 +81,7 @@ make down
 | product-service | http://localhost:8091 | catálogo (GET público) |
 | customer-service | http://localhost:8092 | clientes |
 | shopping-service | http://localhost:8093 | facturación (saga) |
+| assistant (IA) | http://localhost:8095 | `/assistant/chat` (opcional) |
 | Jaeger (trazas) | http://localhost:16686 | OpenTelemetry |
 | Prometheus | http://localhost:9090 | métricas |
 | Grafana | http://localhost:3000 | dashboards (admin/admin) |
@@ -82,7 +96,7 @@ make down
 
 ```bash
 export JAVA_HOME=<ruta-a-tu-JDK-25>
-./mvnw clean verify        # 5 módulos, tests de integración con Testcontainers (requiere Docker)
+./mvnw clean verify        # 6 módulos, tests de integración con Testcontainers (requiere Docker)
 ```
 
 ## Ejecutar un servicio en local (sin Docker, perfil H2)
@@ -105,6 +119,7 @@ Cada microservicio usa **arquitectura hexagonal**: `domain` (modelos, puertos, c
 | product-service | 8091 | Catálogo (catálogo público; escrituras protegidas) |
 | customer-service | 8092 | Clientes y regiones |
 | shopping-service | 8093 | Facturación; saga + outbox |
+| assistant | 8095 | Asistente IA (Spring AI, opcional) |
 
 ## 🌿 Ramas por episodio
 `main` es el estado más avanzado. Hay una rama por episodio: `01-multimodulo` … `15-spring-ai` y `16-frontend`.
@@ -113,9 +128,11 @@ Cada microservicio usa **arquitectura hexagonal**: `domain` (modelos, puertos, c
 Ver la carpeta [`docs/`](docs/):
 - `PLAN-IMPLEMENTACION.md` — plan completo de la migración (ep. 1–15).
 - `TDD-vs-TESTCONTAINERS.md` — tests: unitarios vs integración; TDD vs Testcontainers.
+- `EP15-ASISTENTE-SPRING-AI.md` — asistente IA: Tool Calling, MCP, RAG, widget y configuración.
 
 ## 🛠️ Solución de problemas
 - **`make up` falla al construir:** asegúrate de que Docker está corriendo y hay espacio en disco.
 - **Testcontainers no encuentra Docker / cuelgues:** exporta `DOCKER_CONFIG=/tmp/empty-docker-config` para evitar el credential helper.
 - **El frontend no arranca:** usa Node 22 (`nvm use 22`); la CLI de Angular exige `^22.22.3 || ^24.15.0`.
+- **El chat del asistente dice "no disponible":** falta levantar el servicio `assistant` (paso 2). Si lo levantaste **después** de Kong y ves "name resolution failed", **reinicia Kong** (`docker compose -f docker-compose.all.yml restart kong`) para que re-resuelva el DNS. Si `LLM_ENABLED=false`, el chat responde "desactivado" (es correcto).
 - **El catálogo no carga en la web:** revisa que Kong (`:8000`) y product-service estén arriba (`make ps`).
````

### `auth-server/Dockerfile`

````diff
@@ -4,6 +4,7 @@ WORKDIR /workspace
 
 COPY .mvn .mvn
 COPY mvnw pom.xml ./
+COPY assistant/pom.xml assistant/pom.xml
 COPY auth-server/pom.xml auth-server/pom.xml
 COPY product-service/pom.xml product-service/pom.xml
 COPY customer-service/pom.xml customer-service/pom.xml
````

### `customer-service/Dockerfile`

````diff
@@ -5,6 +5,7 @@ WORKDIR /workspace
 COPY .mvn .mvn
 COPY mvnw pom.xml ./
 COPY auth-server/pom.xml auth-server/pom.xml
+COPY assistant/pom.xml assistant/pom.xml
 COPY product-service/pom.xml product-service/pom.xml
 COPY customer-service/pom.xml customer-service/pom.xml
 COPY shopping-service/pom.xml shopping-service/pom.xml
````

### `docker-compose.kong.yml`

````diff
@@ -13,6 +13,8 @@ services:
       KONG_PROXY_ERROR_LOG: /dev/stderr
       KONG_ADMIN_ERROR_LOG: /dev/stderr
       KONG_ADMIN_LISTEN: 0.0.0.0:8001
+      # No cachear fallos de DNS: permite levantar 'assistant' después de Kong sin reiniciarlo.
+      KONG_DNS_ERROR_TTL: "1"
     volumes:
       - ./kong/kong.yml:/kong/kong.yml:ro
     ports:
````

### `kong/kong.yml`

````diff
@@ -36,6 +36,16 @@ services:
           - /invoices
         strip_path: false
 
+  # Ep. 15 — asistente (Spring AI). Solo responde si el servicio 'assistant' está levantado
+  # (docker-compose.assistant.yml, requiere ANTHROPIC_API_KEY).
+  - name: assistant-service
+    url: http://assistant:8095
+    routes:
+      - name: assistant
+        paths:
+          - /assistant
+        strip_path: false
+
 # Rate limiting global (política local, en memoria de cada nodo Kong).
 plugins:
   - name: rate-limiting
````

### `pom.xml`

````diff
@@ -24,6 +24,7 @@
         <module>product-service</module>
         <module>customer-service</module>
         <module>shopping-service</module>
+        <module>assistant</module>
     </modules>
 
     <properties>
````

### `product-service/Dockerfile`

````diff
@@ -6,6 +6,7 @@ WORKDIR /workspace
 COPY .mvn .mvn
 COPY mvnw pom.xml ./
 COPY auth-server/pom.xml auth-server/pom.xml
+COPY assistant/pom.xml assistant/pom.xml
 COPY product-service/pom.xml product-service/pom.xml
 COPY customer-service/pom.xml customer-service/pom.xml
 COPY shopping-service/pom.xml shopping-service/pom.xml
````

### `shopping-service/Dockerfile`

````diff
@@ -5,6 +5,7 @@ WORKDIR /workspace
 COPY .mvn .mvn
 COPY mvnw pom.xml ./
 COPY auth-server/pom.xml auth-server/pom.xml
+COPY assistant/pom.xml assistant/pom.xml
 COPY product-service/pom.xml product-service/pom.xml
 COPY customer-service/pom.xml customer-service/pom.xml
 COPY shopping-service/pom.xml shopping-service/pom.xml
````

## Código nuevo

### `.env.example`

````text
# Copia este archivo a ".env" (misma carpeta que los docker-compose*.yml) y rellena los valores.
# Docker Compose lo lee automáticamente para sustituir ${VARIABLE} en los compose.
# NO subas tu .env real al repositorio (ya está en .gitignore).

# --- Asistente IA (ep. 15) ---
# Activa el LLM. false = arranca sin clave y el asistente responde "desactivado".
LLM_ENABLED=false

# Modelo de Anthropic. Haiku es el más económico (recomendado para pruebas).
# Otros: claude-sonnet-4-5 (más capaz, más caro).
LLM_MODEL=claude-haiku-4-5

# Tu clave de Anthropic (solo necesaria si LLM_ENABLED=true).
ANTHROPIC_API_KEY=
````

### `assistant/Dockerfile`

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
COPY assistant/pom.xml assistant/pom.xml
RUN --mount=type=cache,target=/root/.m2 chmod +x mvnw && ./mvnw -q -pl assistant -am dependency:go-offline -DskipTests || true

COPY assistant/src assistant/src
RUN --mount=type=cache,target=/root/.m2 ./mvnw -q -pl assistant -am clean package -DskipTests

# ---------- runtime stage ----------
FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /workspace/assistant/target/*.jar app.jar
EXPOSE 8095
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
````

### `assistant/pom.xml`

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

    <artifactId>assistant</artifactId>
    <name>assistant</name>
    <description>Asistente de compras con Spring AI (tools/MCP) sobre los microservicios</description>

    <properties>
        <spring-ai.version>2.1.1</spring-ai.version>
    </properties>

    <dependencyManagement>
        <dependencies>
            <dependency>
                <groupId>org.springframework.ai</groupId>
                <artifactId>spring-ai-bom</artifactId>
                <version>${spring-ai.version}</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
        </dependencies>
    </dependencyManagement>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-actuator</artifactId>
        </dependency>

        <!-- Ep. 15: modelo Claude (Anthropic) vía Spring AI -->
        <dependency>
            <groupId>org.springframework.ai</groupId>
            <artifactId>spring-ai-starter-model-anthropic</artifactId>
        </dependency>
        <!-- Expone las @Tool como servidor MCP -->
        <dependency>
            <groupId>org.springframework.ai</groupId>
            <artifactId>spring-ai-starter-mcp-server-webmvc</artifactId>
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

### `assistant/src/main/java/academy/digitallab/onlinestore/assistant/AssistantApplication.java`

````java
package academy.digitallab.onlinestore.assistant;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Asistente de compras (ep. 15) con Spring AI. Usa un modelo Claude (Anthropic) y expone
 * herramientas (@Tool) que consultan los microservicios; esas mismas herramientas se publican
 * como servidor MCP. Requiere ANTHROPIC_API_KEY para ejecutarse.
 */
@SpringBootApplication
public class AssistantApplication {

    public static void main(String[] args) {
        SpringApplication.run(AssistantApplication.class, args);
    }
}
````

### `assistant/src/main/java/academy/digitallab/onlinestore/assistant/AssistantConfig.java`

````java
package academy.digitallab.onlinestore.assistant;

import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Ep. 15 — registra las herramientas (@Tool de {@link ProductTools}) como un
 * {@link ToolCallbackProvider}, que es lo que el <b>servidor MCP</b> publica para que
 * cualquier cliente MCP (otro LLM, un IDE, otro agente) las descubra e invoque.
 */
@Configuration
public class AssistantConfig {

    @Bean
    public ToolCallbackProvider productToolCallbackProvider(ProductTools productTools) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(productTools)
                .build();
    }
}
````

### `assistant/src/main/java/academy/digitallab/onlinestore/assistant/AssistantController.java`

````java
package academy.digitallab.onlinestore.assistant;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Ep. 15 — endpoint del asistente de compras. El ChatClient usa las herramientas de catálogo
 * para responder con datos reales de los microservicios. Solo activo con {@code LLM_ENABLED=true}.
 */
@RestController
@RequestMapping("/assistant")
@ConditionalOnProperty(prefix = "llm", name = "enabled", havingValue = "true")
public class AssistantController {

    private final ChatClient chatClient;
    private final ProductTools productTools;

    public AssistantController(ChatClient.Builder builder, ProductTools productTools) {
        this.productTools = productTools;
        this.chatClient = builder
                .defaultSystem("""
                        Eres el asistente de compras de una tienda online. Responde en español,
                        de forma breve y útil. Usa las herramientas disponibles para consultar
                        el catálogo real en lugar de inventar productos, precios o stock.
                        Los precios están en dólares estadounidenses (USD).
                        Siempre que nombres un producto, escribe su nombre como enlace a su página, con el id que
                        devuelven las herramientas: [nombre corto](/product/id). Ejemplo: [Teclado X](/product/12).
                        No muestres el id de otra forma ni inventes enlaces.
                        """)
                .build();
    }

    public record ChatRequest(String message) {
    }

    public record ChatResponse(String answer) {
    }

    @PostMapping("/chat")
    public ChatResponse chat(@RequestBody ChatRequest request) {
        String answer = chatClient.prompt()
                .user(request.message())
                .tools(productTools)
                .call()
                .content();
        return new ChatResponse(answer);
    }
}
````

### `assistant/src/main/java/academy/digitallab/onlinestore/assistant/AssistantDisabledController.java`

````java
package academy.digitallab.onlinestore.assistant;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Ep. 15 — respuesta cuando el LLM está desactivado ({@code LLM_ENABLED=false}, por defecto).
 * Permite que el servicio arranque sin {@code ANTHROPIC_API_KEY} y que el widget reciba un
 * mensaje claro en lugar de un error.
 */
@RestController
@RequestMapping("/assistant")
@ConditionalOnProperty(prefix = "llm", name = "enabled", havingValue = "false", matchIfMissing = true)
public class AssistantDisabledController {

    public record ChatRequest(String message) {
    }

    public record ChatResponse(String answer) {
    }

    @PostMapping("/chat")
    public ChatResponse chat(@RequestBody(required = false) ChatRequest request) {
        return new ChatResponse(
                "El asistente con IA está desactivado. Actívalo con LLM_ENABLED=true y una ANTHROPIC_API_KEY válida.");
    }
}
````

### `assistant/src/main/java/academy/digitallab/onlinestore/assistant/LlmToggleEnvironmentPostProcessor.java`

````java
package academy.digitallab.onlinestore.assistant;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.EnvironmentPostProcessor;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.util.Map;

/**
 * Ep. 15 — traduce el interruptor {@code LLM_ENABLED} a la propiedad de Spring AI que activa o
 * desactiva la autoconfiguración del modelo de chat: {@code spring.ai.model.chat}.
 *
 * <p>Con {@code LLM_ENABLED=false} (por defecto) queda en {@code none}: el asistente arranca sin
 * necesidad de {@code ANTHROPIC_API_KEY}. Con {@code true} usa {@code anthropic} (Claude).
 */
public class LlmToggleEnvironmentPostProcessor implements EnvironmentPostProcessor {

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        boolean enabled = environment.getProperty("llm.enabled", Boolean.class, false);
        String provider = enabled ? "anthropic" : "none";
        environment.getPropertySources().addFirst(
                new MapPropertySource("llm-toggle", Map.of("spring.ai.model.chat", provider)));
    }
}
````

### `assistant/src/main/java/academy/digitallab/onlinestore/assistant/ProductTools.java`

````java
package academy.digitallab.onlinestore.assistant;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Ep. 15 — herramientas del asistente. El LLM las invoca (function calling) para consultar
 * datos reales del catálogo. Se exponen además como herramientas MCP por el starter mcp-server.
 */
@Component
public class ProductTools {

    private static final int MAX_RESULTS = 10;

    private final RestClient restClient;

    public ProductTools(@Value("${clients.product.url:http://localhost:8091}") String productUrl) {
        this.restClient = RestClient.builder().baseUrl(productUrl).build();
    }

    /** Detalle de producto que el modelo recibe como resultado de la herramienta. */
    public record ProductInfo(Long id, String name, String description, Double price, Double stock) {
    }

    /** Resumen de un producto: solo lo necesario para comparar, porque cada dato gasta tokens. */
    public record ProductSummary(Long id, String name, Double price, Double stock) {
    }

    /** {@code total} cuenta todas las coincidencias, aunque solo se devuelvan las primeras. */
    public record SearchResult(int total, List<ProductSummary> products) {
    }

    @Tool(description = """
            Busca productos del catálogo por tipo y precio, ordenados por precio. Devuelve como mucho 10 y el total
            de coincidencias. Úsala para buscar, comparar o recomendar. Sin texto, busca en todo el catálogo""")
    public SearchResult searchProducts(
            @ToolParam(required = false, description = "Tipo de producto en inglés y singular, porque los nombres "
                    + "del catálogo están en inglés. Ejemplos: keyboard, wireless mouse, router") String text,
            @ToolParam(required = false, description = "Precio máximo en USD") Double maxPrice,
            @ToolParam(required = false, description = "true para ver primero los más caros; por defecto, los más "
                    + "baratos") Boolean mostExpensiveFirst) {
        List<ProductInfo> catalog = restClient.get().uri("/products").retrieve()
                .body(new ParameterizedTypeReference<>() {});
        return search(catalog, text, maxPrice, Boolean.TRUE.equals(mostExpensiveFirst));
    }

    /** Filtrar y ordenar es trabajo de Java: el modelo se equivoca al hacerlo con cientos de productos. */
    static SearchResult search(List<ProductInfo> catalog, String text, Double maxPrice, boolean mostExpensiveFirst) {
        List<String> words = text == null || text.isBlank()
                ? List.of() : List.of(text.toLowerCase(Locale.ROOT).trim().split("\\s+"));
        Comparator<ProductInfo> byPrice = Comparator.comparing(ProductInfo::price);

        List<ProductInfo> matches = catalog.stream()
                .filter(p -> words.stream().allMatch(whatItIs(p.name())::contains))
                .filter(p -> maxPrice == null || p.price() <= maxPrice)
                .sorted(mostExpensiveFirst ? byPrice.reversed() : byPrice)
                .toList();
        return new SearchResult(matches.size(), matches.stream()
                .limit(MAX_RESULTS)
                .map(p -> new ProductSummary(p.id(), p.name(), p.price(), p.stock()))
                .toList());
    }

    /**
     * Los nombres dicen primero qué es el producto y después con qué funciona: "USB Hub Compatible for PC,
     * Keyboard" es un hub, no un teclado. Se busca solo en la primera parte.
     */
    private static String whatItIs(String name) {
        return name.toLowerCase(Locale.ROOT).split("\\b(for|compatible|suitable)\\b", 2)[0];
    }

    @Tool(description = "Obtiene el detalle de un producto por su identificador")
    public ProductInfo getProduct(@ToolParam(description = "Identificador numérico del producto") Long id) {
        return restClient.get().uri("/products/{id}", id).retrieve().body(ProductInfo.class);
    }
}
````

### `assistant/src/main/resources/META-INF/spring.factories`

````properties
org.springframework.boot.EnvironmentPostProcessor=\
academy.digitallab.onlinestore.assistant.LlmToggleEnvironmentPostProcessor
````

### `assistant/src/main/resources/application.yml`

````yaml
spring:
  application:
    name: assistant
  threads:
    virtual:
      enabled: true
  ai:
    anthropic:
      api-key: ${ANTHROPIC_API_KEY:}
      chat:
        # Modelo LLM. Por defecto Haiku (el más económico). Cambia con LLM_MODEL.
        model: ${LLM_MODEL:claude-haiku-4-5}
    # Expone las @Tool como herramientas de un servidor MCP
    mcp:
      server:
        name: online-store-assistant
        version: 1.0.0

# Interruptor del LLM. Si es false, el asistente arranca SIN clave y /assistant/chat responde
# un mensaje de "desactivado" (un EnvironmentPostProcessor pone spring.ai.model.chat=none).
llm:
  enabled: ${LLM_ENABLED:false}

server:
  port: 8095

clients:
  product:
    url: ${CLIENTS_PRODUCT_URL:http://localhost:8091}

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

### `assistant/src/test/java/academy/digitallab/onlinestore/assistant/ProductToolsTest.java`

````java
package academy.digitallab.onlinestore.assistant;

import academy.digitallab.onlinestore.assistant.ProductTools.ProductInfo;
import academy.digitallab.onlinestore.assistant.ProductTools.ProductSummary;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.LongStream;

import static org.assertj.core.api.Assertions.assertThat;

/** La búsqueda que usa el asistente, con nombres reales del catálogo. */
class ProductToolsTest {

    private final List<ProductInfo> catalog = List.of(
            product(200, "Punk Typewriter Mechanical Gaming Keyboard, 104-Key Wired", 7.37),
            product(175, "Aesthetic And Practical Gaming Keyboard, Layout for Smooth Operation", 5.15),
            product(241, "5-Port USB 3.0 Hub Compatible for /PC/Laptop, Keyboard, Mouse", 3.41),
            product(196, "Wired Keyboard And Mouse Set", 5.5));

    @Test
    void sortsByPriceAndIgnoresProductsThatAreOnlyCompatible() {
        assertThat(ids(ProductTools.search(catalog, "Keyboard", null, false))).containsExactly(175L, 196L, 200L);
        assertThat(ids(ProductTools.search(catalog, "keyboard", null, true))).containsExactly(200L, 196L, 175L);
    }

    @Test
    void filtersByAllTheWordsAndByMaxPrice() {
        assertThat(ids(ProductTools.search(catalog, "gaming keyboard", 6.0, false))).containsExactly(175L);
        assertThat(ids(ProductTools.search(catalog, "printer", null, false))).isEmpty();
    }

    @Test
    void returnsAtMostTenProductsAndTheTotal() {
        List<ProductInfo> many = LongStream.rangeClosed(1, 25).mapToObj(i -> product(i, "Mouse " + i, i)).toList();

        ProductTools.SearchResult result = ProductTools.search(many, null, null, false);

        assertThat(result.total()).isEqualTo(25);
        assertThat(result.products()).hasSize(10);
    }

    private static ProductInfo product(long id, String name, double price) {
        return new ProductInfo(id, name, name, price, 1.0);
    }

    private static List<Long> ids(ProductTools.SearchResult result) {
        return result.products().stream().map(ProductSummary::id).toList();
    }
}
````

### `docker-compose.assistant.yml`

````yaml
# Ep. 15 — Asistente (Spring AI + Claude). Lee las variables desde el archivo .env (misma carpeta).
#   docker compose -f docker-compose.all.yml -f docker-compose.assistant.yml up --build -d assistant
# Con LLM_ENABLED=false arranca sin clave (el widget mostrará "desactivado").
# Con LLM_ENABLED=true necesita una ANTHROPIC_API_KEY válida.
services:
  assistant:
    build:
      context: .
      dockerfile: assistant/Dockerfile
    environment:
      LLM_ENABLED: ${LLM_ENABLED:-false}
      LLM_MODEL: ${LLM_MODEL:-claude-haiku-4-5}
      ANTHROPIC_API_KEY: ${ANTHROPIC_API_KEY:-}
      # El asistente consulta el catálogo directo por DNS de Docker (GET público).
      CLIENTS_PRODUCT_URL: http://product-service:8091
    ports:
      - "8095:8095"
    depends_on:
      product-service:
        condition: service_started
````

### `docs/EP15-ASISTENTE-SPRING-AI.md`

Tiene 371 líneas. Para verlo completo:

```bash
git show especial_ia_final:docs/EP15-ASISTENTE-SPRING-AI.md
```

## Probar

```bash
cp .env.example .env                               # con LLM_ENABLED=false no hace falta clave
docker compose -f docker-compose.all.yml -f docker-compose.assistant.yml up --build -d
curl -H 'Content-Type: application/json' -d '{"message":"¿Qué teclados tienes?"}' \
  http://localhost:8000/assistant/chat
docker compose -f docker-compose.all.yml -f docker-compose.assistant.yml down -v
```

Resultado esperado: con `LLM_ENABLED=false`, el aviso de que el asistente está desactivado. Con `LLM_ENABLED=true` y una
`ANTHROPIC_API_KEY` válida, una respuesta con productos del catálogo.

Pregunta también por «los tres teclados más baratos». El modelo no recorre el catálogo: llama a `searchProducts`, que
filtra y ordena en Java y devuelve 10 productos como mucho. Los tests pasan de 17 a 20.
