# youtube-microservices-spring

Código del curso **"Microservicios Modernos con Spring Boot 4 y Java 25"** — Digital Lab Academy (Eduardo Marchena).
Tienda online (product · customer · shopping) con arquitectura hexagonal, más un **asistente IA** (Spring AI)
y un **frontend Angular**.

- **Backend (este repo):** https://github.com/edumar111/youtube-microservices-spring
- **Frontend (Angular):** https://github.com/edumar111/youtube-frontend-angular

**Stack:** Java 25 · Spring Boot 4.2.x · Maven · PostgreSQL · Docker/Compose · Testcontainers ·
Resilience4j · Kong · OpenTelemetry (Jaeger) · Spring Authorization Server · Kafka (Saga/Outbox) ·
Prometheus/Grafana · Spring AI (Claude + MCP) · Angular 22.

---

## 🚀 Levantar TODO el proyecto (paso a paso)

### 0) Requisitos
- **JDK 25** (Temurin). Exporta `JAVA_HOME` a tu JDK 25 (solo para compilar/tests; no hace falta para Docker).
- **Docker** (Docker Desktop) corriendo.
- **Node 22** (para el frontend). Con nvm: `nvm install 22 && nvm use 22`.
- No necesitas Maven ni Angular CLI instalados: se usan `./mvnw` y la CLI local del frontend.

### 1) Backend completo (microservicios + infraestructura)
Levanta Postgres, Authorization Server, Kafka, product/customer/shopping, Kong, Jaeger, Prometheus y Grafana:
```bash
cd youtube-microservices-spring
make up
# equivale a: docker compose -f docker-compose.all.yml up --build -d
make ps          # ver estado
```
> Primera vez: construye las imágenes (compila cada servicio dentro de su contenedor), tarda varios minutos.

### 2) Asistente IA (opcional — ep. 15)
El asistente (Spring AI + Claude) es un **extra** que necesita una API key. Configúralo con un `.env`:
```bash
cp .env.example .env
# edita .env:  LLM_ENABLED=true   LLM_MODEL=claude-haiku-4-5   ANTHROPIC_API_KEY=sk-ant-...
docker compose -f docker-compose.all.yml -f docker-compose.assistant.yml up --build -d assistant
```
- `LLM_ENABLED=false` (por defecto) → el asistente arranca **sin clave** y el chat responde "desactivado".
- `LLM_MODEL` → modelo de Anthropic; **Haiku es el más económico**.
- El `.env` va en la raíz de este repo y **no se sube** (está en `.gitignore`).

### 3) Frontend (Angular)
En **otra terminal**, clona/entra al repo del frontend y arráncalo:
```bash
git clone https://github.com/edumar111/youtube-frontend-angular
cd youtube-frontend-angular
nvm use 22
npm install
npm start                 # http://localhost:4200
```

### 4) Probar la tienda
Abre **http://localhost:4200**:
1. **Navega y busca** el catálogo y **agrega al carrito** — todo **anónimo** (sin login).
2. Pulsa **"Ir a pagar"** → te pedirá **iniciar sesión** (login estilizado del Authorization Server).
3. Tras pagar verás la factura pasar de **PENDING → CONFIRMED** (saga con Kafka).
4. Si activaste el asistente, usa la **burbuja de chat** (abajo a la derecha) para preguntar por el catálogo.

**Credenciales de demo:** usuario `user` · contraseña `password`.

### 5) Apagar todo
```bash
# backend (+ asistente si lo levantaste)
docker compose -f docker-compose.all.yml -f docker-compose.assistant.yml down -v
# frontend: Ctrl+C en la terminal de 'npm start'
```

---

## 🌐 URLs y puertos

| Servicio | URL | Notas |
|---|---|---|
| Frontend (Angular) | http://localhost:4200 | tienda |
| API Gateway (Kong) | http://localhost:8000 | entrada única a la API |
| Kong Admin | http://localhost:8001 | administración de Kong |
| Authorization Server | http://localhost:9000 | login OIDC (`/login`) |
| product-service | http://localhost:8091 | catálogo (GET público) |
| customer-service | http://localhost:8092 | clientes |
| shopping-service | http://localhost:8093 | facturación (saga) |
| assistant (IA) | http://localhost:8095 | `/assistant/chat` (opcional) |
| Jaeger (trazas) | http://localhost:16686 | OpenTelemetry |
| Prometheus | http://localhost:9090 | métricas |
| Grafana | http://localhost:3000 | dashboards (admin/admin) |
| PostgreSQL | localhost:5432 | store/store |
| Kafka | localhost:9092 | saga/outbox |

**Token de servicio (client_credentials):** `make token`

---

## ✅ Compilar y ejecutar los tests

```bash
export JAVA_HOME=<ruta-a-tu-JDK-25>
./mvnw clean verify        # 6 módulos, tests de integración con Testcontainers (requiere Docker)
```

## Ejecutar un solo servicio o todo el backend
Desde la raíz del repo:
```bash
./mvnw -pl product-service spring-boot:run   # ejecuta un solo servicio (H2 en memoria)
make up                                      # levanta el backend con Docker, sin el asistente
```

## Modo desarrollo: infraestructura en Docker, servicios en local
`docker-compose.dev.yml` levanta PostgreSQL, Kafka, Kong, Jaeger, Prometheus y Grafana. Los microservicios se
ejecutan en tu máquina, desde el IDE o con `./mvnw`.

**1) Infraestructura**
```bash
make dev
# o solo lo mínimo:
docker compose -f docker-compose.dev.yml up -d postgres kafka
```

**2) Servicios**, cada uno en su terminal y en este orden:
```bash
# auth-server (9000)
./mvnw -pl auth-server spring-boot:run

# product-service (8091), con el catálogo real
SPRING_PROFILES_ACTIVE=postgres,docker APP_SAGA_ENABLED=true ./mvnw -pl product-service spring-boot:run

# customer-service (8092)
SPRING_PROFILES_ACTIVE=postgres ./mvnw -pl customer-service spring-boot:run

# shopping-service (8093)
SPRING_PROFILES_ACTIVE=postgres APP_SAGA_ENABLED=true ./mvnw -pl shopping-service spring-boot:run

# assistant (8095), opcional
./mvnw -pl assistant spring-boot:run
```
Sin esas variables, los servicios usan H2 en memoria y la saga de Kafka queda desactivada. En IntelliJ se definen en
*Run Configuration → Environment variables*.

**3) Comprobar y apagar**
```bash
curl localhost:8091/actuator/health    # directo al servicio
curl localhost:8000/products           # a través de Kong
make dev-down                          # conserva los datos de PostgreSQL y Kafka
```

> No combines `make dev` con `make up`: usan los mismos puertos y comparten los volúmenes de PostgreSQL y Kafka
> (`make down` borra esos datos).

---

## 🧭 Arquitectura (resumen)

Diagramas completos en [`docs/ARQUITECTURA.md`](docs/ARQUITECTURA.md).

Cada microservicio usa **arquitectura hexagonal**: `domain` (modelos, puertos, casos de uso) aislado de
`infrastructure` (adaptadores REST y de persistencia). Decisiones canónicas: **sin Eureka** (DNS de Docker),
**sin Config Server** (config 12-Factor), **sin Feign** (RestClient + HTTP Interfaces), **sin Keycloak**
(Spring Authorization Server), **API Gateway = Kong**.

| Módulo | Puerto | Responsabilidad |
|---|---|---|
| auth-server | 9000 | Emite JWT (OAuth2/OIDC) |
| product-service | 8091 | Catálogo (catálogo público; escrituras protegidas) |
| customer-service | 8092 | Clientes y regiones |
| shopping-service | 8093 | Facturación; saga + outbox |
| assistant | 8095 | Asistente IA (Spring AI, opcional) |

## 🌿 Ramas por episodio
Cada video con código tiene dos ramas: `_base`, el proyecto al empezar, y `_final`, al terminar. Las dos traen
`AYUDA_EPISODIO.md`, con todo el código que cambia y cómo probarlo.

```bash
git checkout t2_episodio_03_base
git diff t2_episodio_03_base..t2_episodio_03_final
```

| Video | Tema | Rama base | Rama final |
|---|---|---|---|
| T1 · 2 | Tu primer microservicio en 10 minutos | `t1_episodio_02_base` | `t1_episodio_02_final` |
| T1 · 4 | Arquitectura hexagonal | `t1_episodio_04_base` | `t1_episodio_04_final` |
| T1 · 5 | De uno a tres servicios: Customer y Shopping | `t1_episodio_05_base` | `t1_episodio_05_final` |
| T1 · 6 | Docker y Compose | `t1_episodio_06_base` | `t1_episodio_06_final` |
| T1 · 7 | Testcontainers | `t1_episodio_07_base` | `t1_episodio_07_final` |
| T1 · 8 | Configuración sin dolor | `t1_episodio_08_base` | `t1_episodio_08_final` |
| T1 · 9 | Virtual threads | `t1_episodio_09_base` | `t1_episodio_09_final` |
| T1 · 10 | GraalVM (lateral) | `t1_episodio_10_base` | `t1_episodio_10_final` |
| T2 · 1 | Adiós Feign, adiós Eureka | `t2_episodio_01_base` | `t2_episodio_01_final` |
| T2 · 2 | Retry | `t2_episodio_02_base` | `t2_episodio_02_final` |
| T2 · 3 | Resilience4j | `t2_episodio_03_base` | `t2_episodio_03_final` |
| T2 · 4 | Kong | `t2_episodio_04_base` | `t2_episodio_04_final` |
| T2 · 5 | OpenTelemetry | `t2_episodio_05_base` | `t2_episodio_05_final` |
| T2 · 6 | Seguridad con OAuth2 y JWT | `t2_episodio_06_base` | `t2_episodio_06_final` |
| T2 · 7 | Kafka, Saga y Outbox | `t2_episodio_07_base` | `t2_episodio_07_final` |
| T2 · 8 | Métricas y alertas | `t2_episodio_08_base` | `t2_episodio_08_final` |
| T2 · 9 | Todo el sistema con un comando | `t2_episodio_09_base` | `t2_episodio_09_final` |
| T2 · 10 | El cobro duplicado (PAY-017) (lateral) | `t2_episodio_10_base` | `t2_episodio_10_final` |
| Especial | Asistente de compras con Spring AI | `especial_ia_base` | `especial_ia_final` |
| Especial | Outbox con CDC: del sondeo a Debezium (lateral) | `especial_cdc_base` | `especial_cdc_final` |

Las ramas laterales no forman parte de la línea principal: su código no está en `main` ni en los episodios siguientes.

Las ramas antiguas (`01-multimodulo` … `16-frontend`) se conservan con la numeración original del curso.

## 📚 Documentación
Ver la carpeta [`docs/`](docs/):
- [`ARQUITECTURA.md`](docs/ARQUITECTURA.md) — seis diagramas: vista general, saga, hexagonal, seguridad, observabilidad y datos.
- `PLAN-IMPLEMENTACION.md` — plan completo de la migración (ep. 1–15).
- `PLAN-RAMAS-EPISODIOS.md` — plan de las ramas por episodio (ya ejecutado).
- `TDD-vs-TESTCONTAINERS.md` — tests: unitarios vs integración; TDD vs Testcontainers.
- `EP15-ASISTENTE-SPRING-AI.md` — asistente IA: Tool Calling, MCP, RAG, widget y configuración.

## 🛠️ Solución de problemas
- **`make up` falla al construir:** asegúrate de que Docker está corriendo y hay espacio en disco.
- **Testcontainers no encuentra Docker / cuelgues:** exporta `DOCKER_CONFIG=/tmp/empty-docker-config` para evitar el credential helper.
- **El frontend no arranca:** usa Node 22 (`nvm use 22`); la CLI de Angular exige `^22.22.3 || ^24.15.0`.
- **El chat del asistente dice "no disponible":** falta levantar el servicio `assistant` (paso 2). Si lo levantaste **después** de Kong y ves "name resolution failed", **reinicia Kong** (`docker compose -f docker-compose.all.yml restart kong`) para que re-resuelva el DNS. Si `LLM_ENABLED=false`, el chat responde "desactivado" (es correcto).
- **El catálogo no carga en la web:** revisa que Kong (`:8000`) y product-service estén arriba (`make ps`).
