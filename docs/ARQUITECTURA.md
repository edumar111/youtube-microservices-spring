# Arquitectura en diagramas

Seis vistas del sistema tal como está en `main`. Los diagramas están en Mermaid, así que GitHub los muestra
directamente y sus cambios se ven en `git diff`. Los dos primeros tienen además una versión animada en SVG.

1. [Vista general](#1-vista-general)
2. [Saga y outbox](#2-saga-y-outbox)
3. [Arquitectura hexagonal](#3-arquitectura-hexagonal)
4. [Seguridad con JWT](#4-seguridad-con-jwt)
5. [Observabilidad](#5-observabilidad)
6. [Datos](#6-datos)

## 1. Vista general

Angular llama a la API a través de Kong. El login va directo a `auth-server`. El asistente es opcional.

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="diagramas/vista-general-dark.svg">
  <img alt="Vista general: Angular, Kong, auth-server, microservicios, PostgreSQL, Kafka y asistente" src="diagramas/vista-general-light.svg">
</picture>

```mermaid
flowchart LR
    spa["Angular SPA<br/>:4200"]
    claude["API de Claude"]

    subgraph docker["Docker Compose"]
        auth["auth-server<br/>:9000"]
        kong["Kong<br/>API Gateway :8000"]
        customer["customer-service<br/>:8092"]
        shopping["shopping-service<br/>:8093"]
        product["product-service<br/>:8091"]
        assistant["assistant (opcional)<br/>:8095"]
        kafka{{"Kafka<br/>:9092"}}
        pg[("PostgreSQL :5432<br/>una base por servicio")]
    end

    spa -->|"login (PKCE)"| auth
    spa -->|API| kong
    kong -->|"/customers, /regions"| customer
    kong -->|"/invoices"| shopping
    kong -->|"/products, /categories"| product
    kong -->|"/assistant"| assistant
    shopping -->|HTTP| customer
    shopping -->|HTTP| product
    assistant -->|HTTP| product
    assistant -.->|"si LLM_ENABLED=true"| claude
    shopping <-.->|saga| kafka
    product <-.->|saga| kafka
    customer --> pg
    shopping --> pg
    product --> pg
```

Código: [`docker-compose.yml`](../docker-compose.yml) · [`kong/kong.yml`](../kong/kong.yml) ·
[`docker-compose.assistant.yml`](../docker-compose.assistant.yml)

## 2. Saga y outbox

La factura y su evento se guardan en la misma transacción. El stock se descuenta después, de forma asíncrona, y el
resultado confirma o cancela la factura.

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="diagramas/saga-outbox-dark.svg">
  <img alt="Saga: la factura pasa de PENDING a CONFIRMED o CANCELLED a través de la outbox y Kafka" src="diagramas/saga-outbox-light.svg">
</picture>

```mermaid
sequenceDiagram
    actor C as Cliente
    box shopping-service
        participant I as InvoiceService
        participant SL as StockProcessedListener
        participant R as OutboxRelay
    end
    participant SDB as shoppingdb
    participant K as Kafka
    box product-service
        participant PL as InvoiceCreatedListener
        participant PS as ProductService
    end

    C->>I: POST /invoices
    rect rgba(128, 128, 128, 0.15)
        Note over I,SDB: Una sola transacción
        I->>SDB: guarda la factura en PENDING
        I->>SDB: guarda InvoiceCreated en outbox_event
    end
    I-->>C: 201, factura PENDING

    loop Cada segundo
        R->>SDB: lee eventos con sent = false
        R->>K: publica en invoice-created
        R->>SDB: marca sent = true
    end

    K->>PL: invoice-created
    PL->>PS: discountStock(eventId, items)
    Note over PS: Una sola transacción:<br/>todos los ítems o ninguno,<br/>y registra el evento
    alt Hay stock para todos los ítems
        PL->>K: stock-processed (success = true)
    else Falta stock u ocurre otro error
        PL->>K: stock-processed (success = false)
    end

    K->>SL: stock-processed
    SL->>I: updateState(CONFIRMED o CANCELLED)
    I->>SDB: actualiza el estado de la factura
```

La saga solo se activa con `APP_SAGA_ENABLED=true`. Sin esa variable, la factura se queda en `PENDING`.

El stock se descuenta en una sola transacción: si falla un ítem, no se descuenta ninguno y la factura queda en
`CANCELLED`.

Un evento puede llegar más de una vez: por ejemplo, si `OutboxRelay` publica y se cae antes de marcar `sent = true`. Cada
evento lleva un `eventId`, que `product-service` guarda en `processed_event` junto con el descuento. Si el evento se
repite, no se descuenta de nuevo: solo se vuelve a publicar el mismo resultado.

Código: [`InvoiceService`](../shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/domain/service/InvoiceService.java) ·
[`OutboxRelay`](../shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/messaging/OutboxRelay.java) ·
[`InvoiceCreatedListener`](../product-service/src/main/java/academy/digitallab/onlinestore/product/infrastructure/messaging/InvoiceCreatedListener.java) ·
[`StockProcessedListener`](../shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/messaging/StockProcessedListener.java)

## 3. Arquitectura hexagonal

Ejemplo con `shopping-service`, el servicio con más puertos. Los adaptadores dependen del dominio, nunca al revés. Las
líneas punteadas unen cada puerto con la clase que lo implementa.

```mermaid
flowchart LR
    http(["HTTP"])
    topicIn(["Kafka<br/>stock-processed"])

    subgraph entrada["Infraestructura: entrada"]
        controller["InvoiceController"]
        listener["StockProcessedListener"]
    end

    subgraph dominio["Dominio"]
        useCase{{"InvoiceUseCase<br/>puerto de entrada"}}
        service["InvoiceService"]
        repoPort{{"InvoiceRepositoryPort"}}
        outboxPort{{"OutboxPort"}}
        productPort{{"ProductClientPort"}}
        customerPort{{"CustomerClientPort"}}
    end

    subgraph salida["Infraestructura: salida"]
        repoAdapter["InvoicePersistenceAdapter"]
        outboxAdapter["OutboxPersistenceAdapter"]
        productAdapter["ProductClientAdapter<br/>Resilience4j"]
        customerAdapter["CustomerClientAdapter<br/>Resilience4j"]
    end

    db[("shoppingdb")]
    productApi(["product-service"])
    customerApi(["customer-service"])

    http --> controller --> useCase
    topicIn --> listener --> useCase
    useCase -.- service
    service --> repoPort
    service --> outboxPort
    service --> productPort
    service --> customerPort
    repoPort -.- repoAdapter
    outboxPort -.- outboxAdapter
    productPort -.- productAdapter
    customerPort -.- customerAdapter
    repoAdapter --> db
    outboxAdapter --> db
    productAdapter --> productApi
    customerAdapter --> customerApi
```

`OutboxRelay` no aparece porque no pasa por el dominio: lee la outbox y publica en Kafka desde la infraestructura.

Código: [`domain/`](../shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/domain) ·
[`infrastructure/`](../shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure)

## 4. Seguridad con JWT

`auth-server` firma el token y cada servicio lo valida por su cuenta con la clave pública. Kong no valida tokens. El
ejemplo consulta una factura, que además reenvía el token a otros dos servicios.

```mermaid
sequenceDiagram
    actor U as Usuario
    participant A as Angular SPA
    participant AS as auth-server
    participant K as Kong
    participant S as shopping-service
    participant O as product y customer

    rect rgba(128, 128, 128, 0.15)
        Note over U,AS: Emisión: Authorization Code con PKCE
        A->>AS: /oauth2/authorize + code_challenge
        AS->>U: página de login
        U->>AS: usuario y contraseña
        AS-->>A: redirección con el code
        A->>AS: /oauth2/token + code + code_verifier
        AS-->>A: JWT firmado con RSA
    end

    Note over A,O: Validación en cada servicio
    A->>K: GET /invoices/{id} + Bearer JWT
    K->>S: reenvía la petición
    opt La clave pública no está en caché
        S->>AS: GET /oauth2/jwks
        AS-->>S: claves públicas
    end
    alt Firma válida y token vigente
        S->>O: GET con el mismo Bearer JWT
        O-->>S: datos del producto y del cliente
        S-->>A: 200, factura completa
    else Token ausente, inválido o vencido
        S-->>A: 401
    end
```

Son públicos los `GET` de `/products` y `/categories` (excepto `/products/{id}/stock`) y `/actuator/**`.

Código: [`AuthorizationServerConfig`](../auth-server/src/main/java/academy/digitallab/onlinestore/authserver/config/AuthorizationServerConfig.java) ·
[`SecurityConfig` de product](../product-service/src/main/java/academy/digitallab/onlinestore/product/infrastructure/config/SecurityConfig.java) ·
[`BearerTokenRelayInterceptor`](../shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/config/BearerTokenRelayInterceptor.java)

## 5. Observabilidad

Los servicios envían sus trazas a Jaeger. Con las métricas es al revés: Prometheus las pide a cada servicio.

```mermaid
flowchart LR
    subgraph servicios["Microservicios"]
        product["product-service"]
        customer["customer-service"]
        shopping["shopping-service"]
    end

    jaeger["Jaeger<br/>:16686"]
    prometheus["Prometheus<br/>:9090"]
    grafana["Grafana<br/>:3000"]
    alerts["alerts.yml<br/>InstanceDown, HighHttpServerErrors"]

    product -->|"trazas OTLP :4318"| jaeger
    customer -->|"trazas OTLP :4318"| jaeger
    shopping -->|"trazas OTLP :4318"| jaeger
    prometheus -->|"/actuator/prometheus cada 10 s"| product
    prometheus -->|"/actuator/prometheus cada 10 s"| customer
    prometheus -->|"/actuator/prometheus cada 10 s"| shopping
    alerts -.->|reglas| prometheus
    grafana -->|consulta| prometheus
```

`auth-server` y `assistant` no envían trazas ni métricas. Las alertas se ven en Prometheus; no hay Alertmanager que
las notifique.

Código: [`docker-compose.observability.yml`](../docker-compose.observability.yml) ·
[`observability/`](../observability)

## 6. Datos

Cada servicio tiene su propia base dentro del mismo PostgreSQL. Las líneas continuas son claves foráneas. Las
punteadas son referencias por id sin clave foránea; las que cruzan de una base a otra no pueden tenerla.

```mermaid
erDiagram
    tbl_categories["productdb: tbl_categories"] {
        bigint id PK
        varchar name
    }
    tbl_products["productdb: tbl_products"] {
        bigint id PK
        varchar name
        varchar description
        double stock
        double price
        varchar status
        date create_at
        varchar image_url
        bigint category_id FK
    }
    processed_event["productdb: processed_event"] {
        varchar event_id PK
        boolean success
        varchar reason
        timestamp processed_at
    }
    tbl_regions["customerdb: tbl_regions"] {
        bigint id PK
        varchar name
    }
    tbl_customers["customerdb: tbl_customers"] {
        bigint id PK
        varchar first_name
        varchar last_name
        varchar email UK
        varchar photo_url
        bigint region_id FK
        varchar state
    }
    tbl_invoices["shoppingdb: tbl_invoices"] {
        bigint id PK
        varchar number_invoice
        varchar description
        bigint customer_id "id en customerdb"
        date create_at
        varchar state
    }
    tbl_invoice_items["shoppingdb: tbl_invoice_items"] {
        bigint id PK
        double quantity
        double price
        bigint product_id "id en productdb"
        bigint invoice_id FK
    }
    outbox_event["shoppingdb: outbox_event"] {
        bigint id PK
        varchar aggregate_type
        bigint aggregate_id "id de la factura"
        varchar event_type
        varchar payload
        timestamp created_at
        boolean sent
    }

    tbl_categories |o--o{ tbl_products : clasifica
    tbl_regions |o--o{ tbl_customers : agrupa
    tbl_invoices |o--o{ tbl_invoice_items : contiene
    tbl_customers |o..o{ tbl_invoices : "customer_id"
    tbl_products |o..o{ tbl_invoice_items : "product_id"
    tbl_invoices |o..o{ outbox_event : "aggregate_id"
```

Código: [`product`](../product-service/src/main/resources/schema.sql) ·
[`customer`](../customer-service/src/main/resources/schema.sql) ·
[`shopping`](../shopping-service/src/main/resources/schema.sql)
