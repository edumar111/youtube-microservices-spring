# Especial — Outbox con CDC: del sondeo a Debezium

- Rama base: `especial_cdc_base`
- Rama final: `especial_cdc_final`

## Objetivo

Publicar los eventos de la outbox sin consultar la tabla cada segundo. Debezium lee el log de transacciones de PostgreSQL
(WAL) y los envía a Kafka; `OutboxRelay` y la columna `sent` desaparecen. La tabla outbox se queda, porque PostgreSQL y Kafka
no comparten transacción.

El capítulo lo deja preparado para producción: usuario con permisos mínimos, límite al WAL retenido, latido, métricas,
alertas, limpieza de la tabla y pasos de recuperación. Están en `docs/ESPECIAL-CDC-DEBEZIUM.md`, en la rama final.

> Los comentarios `Ep. N` del código usan la numeración original del curso, que no coincide con la de los videos.

## Cómo usar

```bash
git checkout especial_cdc_base                    # el proyecto al empezar el video
git diff especial_cdc_base..especial_cdc_final                # todo lo que cambia
git checkout especial_cdc_final                   # el proyecto al terminar
```

## Archivos

| Estado | Archivo | Añadidas | Quitadas |
| --- | --- | ---: | ---: |
| modificado | `README.md` | 2 | 0 |
| nuevo | `debezium/Dockerfile` | 9 | 0 |
| nuevo | `debezium/jmx-exporter.yml` | 12 | 0 |
| nuevo | `debezium/preparar-bd.sh` | 8 | 0 |
| nuevo | `debezium/preparar-bd.sql` | 38 | 0 |
| nuevo | `debezium/registrar-conector.sh` | 14 | 0 |
| nuevo | `debezium/shopping-outbox.json` | 36 | 0 |
| modificado | `docker-compose.observability.yml` | 11 | 0 |
| modificado | `docker-compose.yml` | 75 | 0 |
| nuevo | `docs/ESPECIAL-CDC-DEBEZIUM.md` | 88 | 0 |
| modificado | `observability/prometheus/alerts.yml` | 30 | 0 |
| modificado | `observability/prometheus/prometheus.yml` | 7 | 0 |
| modificado | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/domain/port/out/OutboxPort.java` | 2 | 1 |
| modificado | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/domain/service/InvoiceService.java` | 7 | 3 |
| modificado | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/adapter/out/persistence/OutboxJpaRepository.java` | 6 | 2 |
| modificado | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/adapter/out/persistence/entity/OutboxEventEntity.java` | 2 | 13 |
| modificado | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/config/SagaConfig.java` | 1 | 1 |
| nuevo | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/messaging/OutboxCleaner.java` | 42 | 0 |
| eliminado | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/messaging/OutboxRelay.java` | 0 | 58 |
| modificado | `shopping-service/src/main/resources/application.yml` | 4 | 2 |
| modificado | `shopping-service/src/main/resources/data.sql` | 10 | 12 |
| modificado | `shopping-service/src/main/resources/schema.sql` | 4 | 4 |
| nuevo | `shopping-service/src/test/java/academy/digitallab/onlinestore/shopping/OutboxCdcTest.java` | 159 | 0 |
| modificado | `shopping-service/src/test/java/academy/digitallab/onlinestore/shopping/ShoppingServiceIntegrationTest.java` | 11 | 2 |

## Código que se modifica

### `README.md`

````diff
@@ -73,6 +73,7 @@ make down
 | Grafana | http://localhost:3000 | dashboards (admin/admin) |
 | PostgreSQL | localhost:5432 | store/store |
 | Kafka | localhost:9092 | saga/outbox |
+| Kafka Connect (Debezium) | http://localhost:8083 | estado del conector; solo desde este equipo |
 
 **Token de servicio (client_credentials):** `make token`
 
@@ -112,6 +113,7 @@ Cada microservicio usa **arquitectura hexagonal**: `domain` (modelos, puertos, c
 ## 📚 Documentación
 Ver la carpeta [`docs/`](docs/):
 - `PLAN-IMPLEMENTACION.md` — plan completo de la migración (ep. 1–15).
+- [`ESPECIAL-CDC-DEBEZIUM.md`](docs/ESPECIAL-CDC-DEBEZIUM.md) — outbox con Debezium: por qué, producción y qué hacer si falla.
 - `TDD-vs-TESTCONTAINERS.md` — tests: unitarios vs integración; TDD vs Testcontainers.
 
 ## 🛠️ Solución de problemas
````

### `docker-compose.observability.yml`

````diff
@@ -22,6 +22,17 @@ services:
     ports:
       - "9090:9090"
 
+  # Especial CDC — métricas de PostgreSQL: cuánto WAL retiene el slot de Debezium
+  postgres-exporter:
+    image: prometheuscommunity/postgres-exporter:v0.20.1
+    environment:
+      DATA_SOURCE_URI: postgres:5432/shoppingdb?sslmode=disable
+      DATA_SOURCE_USER: monitor
+      DATA_SOURCE_PASS: ${MONITOR_DB_PASSWORD:-monitor}
+    depends_on:
+      debezium-db:
+        condition: service_completed_successfully
+
   # Ep. 13 — Grafana (datasource y dashboard provisionados)
   grafana:
     image: grafana/grafana:11.4.0
````

### `docker-compose.yml`

````diff
@@ -6,6 +6,8 @@ services:
 
   postgres:
     image: postgres:17-alpine
+    # Especial CDC — WAL lógico para Debezium. Si se detiene, retiene como mucho 1 GB de WAL y no llena el disco.
+    command: ["postgres", "-c", "wal_level=logical", "-c", "max_slot_wal_keep_size=1GB"]
     environment:
       POSTGRES_USER: store
       POSTGRES_PASSWORD: store
@@ -49,9 +51,81 @@ services:
       KAFKA_TRANSACTION_STATE_LOG_REPLICATION_FACTOR: 1
       KAFKA_TRANSACTION_STATE_LOG_MIN_ISR: 1
       KAFKA_GROUP_INITIAL_REBALANCE_DELAY_MS: 0
+      # Los mensajes y los offsets de Debezium sobreviven a los reinicios
+      KAFKA_LOG_DIRS: /var/lib/kafka/data
+    volumes:
+      - kafkadata:/var/lib/kafka/data
     ports:
       - "9092:9092"
 
+  # Especial CDC — Debezium lee la outbox del WAL y la publica en Kafka
+  connect:
+    build:
+      context: .
+      dockerfile: debezium/Dockerfile
+    environment:
+      BOOTSTRAP_SERVERS: kafka:9092
+      GROUP_ID: onlinestore-connect
+      CONFIG_STORAGE_TOPIC: connect-configs
+      OFFSET_STORAGE_TOPIC: connect-offsets
+      STATUS_STORAGE_TOPIC: connect-status
+      # Con un solo broker no puede haber más de una copia; en producción, 3
+      CONNECT_CONFIG_STORAGE_REPLICATION_FACTOR: 1
+      CONNECT_OFFSET_STORAGE_REPLICATION_FACTOR: 1
+      CONNECT_STATUS_STORAGE_REPLICATION_FACTOR: 1
+      OFFSET_FLUSH_INTERVAL_MS: 10000
+      HEAP_OPTS: -Xms256m -Xmx512m
+      # El conector lee la contraseña del entorno: no aparece en su configuración ni en la API REST
+      CONNECT_CONFIG_PROVIDERS: env
+      CONNECT_CONFIG_PROVIDERS_ENV_CLASS: org.apache.kafka.common.config.provider.EnvVarConfigProvider
+      CONNECT_CONFIG_PROVIDERS_ENV_PARAM_ALLOWLIST_PATTERN: DEBEZIUM_DB_PASSWORD
+      DEBEZIUM_DB_PASSWORD: ${DEBEZIUM_DB_PASSWORD:-debezium}
+    ports:
+      # La API REST no pide credenciales: solo se abre en este equipo
+      - "127.0.0.1:8083:8083"
+    healthcheck:
+      test: ["CMD", "curl", "-sf", "http://localhost:8083/connectors"]
+      interval: 5s
+      timeout: 5s
+      retries: 30
+    restart: unless-stopped
+    depends_on:
+      postgres:
+        condition: service_healthy
+      kafka:
+        condition: service_started
+
+  # Crea el usuario, la publicación y la tabla de latido, y termina
+  debezium-db:
+    image: postgres:17-alpine
+    environment:
+      PGHOST: postgres
+      PGDATABASE: shoppingdb
+      PGUSER: store
+      PGPASSWORD: store
+      DEBEZIUM_DB_PASSWORD: ${DEBEZIUM_DB_PASSWORD:-debezium}
+      MONITOR_DB_PASSWORD: ${MONITOR_DB_PASSWORD:-monitor}
+    volumes:
+      - ./debezium:/debezium:ro
+    entrypoint: ["/debezium/preparar-bd.sh"]
+    restart: on-failure
+    depends_on:
+      postgres:
+        condition: service_healthy
+
+  # Registra el conector y termina
+  debezium-connector:
+    image: quay.io/debezium/connect:3.7.1.Final
+    volumes:
+      - ./debezium:/debezium:ro
+    entrypoint: ["/debezium/registrar-conector.sh"]
+    restart: on-failure
+    depends_on:
+      connect:
+        condition: service_healthy
+      debezium-db:
+        condition: service_completed_successfully
+
   product-service:
     build:
       context: .
@@ -124,3 +198,4 @@ services:
 
 volumes:
   pgdata:
+  kafkadata:
````

### `observability/prometheus/alerts.yml`

````diff
@@ -19,3 +19,33 @@ groups:
         annotations:
           summary: "Errores 5xx elevados en {{ $labels.job }}"
           description: "Más de 1 req/s con estado 5xx en los últimos 5 minutos."
+
+  # Especial CDC — la publicación de eventos depende de Debezium: si se detiene, las facturas se quedan en PENDING.
+  - name: debezium
+    rules:
+      - alert: DebeziumConnectorDown
+        expr: debezium_connected == 0 or kafka_connect_connector_failed_task_count > 0
+        for: 1m
+        labels:
+          severity: critical
+        annotations:
+          summary: "El conector de Debezium no está publicando eventos"
+          description: "Revisa http://localhost:8083/connectors/shopping-outbox/status."
+
+      - alert: ReplicationSlotInactive
+        expr: pg_replication_slots_slot_is_active == 0 or absent(pg_replication_slots_slot_is_active)
+        for: 1m
+        labels:
+          severity: critical
+        annotations:
+          summary: "Nadie está leyendo el slot de replicación de la outbox"
+          description: "PostgreSQL retiene WAL hasta el límite de max_slot_wal_keep_size; si lo supera, el slot se pierde."
+
+      - alert: ReplicationSlotWalHigh
+        expr: pg_replication_slots_pg_wal_lsn_diff > 500e6
+        for: 5m
+        labels:
+          severity: warning
+        annotations:
+          summary: "El slot {{ $labels.slot_name }} retiene más de 500 MB de WAL"
+          description: "Debezium va atrasado o está detenido. El límite es 1 GB."
````

### `observability/prometheus/prometheus.yml`

````diff
@@ -19,3 +19,10 @@ scrape_configs:
     metrics_path: /actuator/prometheus
     static_configs:
       - targets: ['shopping-service:8093']
+  # Especial CDC — Debezium (JMX) y el slot de replicación de PostgreSQL
+  - job_name: debezium
+    static_configs:
+      - targets: ['connect:9404']
+  - job_name: postgres
+    static_configs:
+      - targets: ['postgres-exporter:9187']
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/domain/port/out/OutboxPort.java`

````diff
@@ -2,7 +2,8 @@ package academy.digitallab.onlinestore.shopping.domain.port.out;
 
 /**
  * Puerto de salida del patrón Outbox (ep. 12): registra un evento en la misma transacción
- * local que la escritura de negocio, garantizando atomicidad. Un relay lo publica luego a Kafka.
+ * local que la escritura de negocio, garantizando atomicidad. Debezium lo lee del WAL y lo
+ * publica en el topic que se llama como {@code eventType}.
  */
 public interface OutboxPort {
 
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/domain/service/InvoiceService.java`

````diff
@@ -48,8 +48,8 @@ public class InvoiceService implements InvoiceUseCase {
     @Transactional
     public Invoice create(Invoice invoice) {
         // Ep. 12 — Saga + Outbox: la factura nace en estado PENDING y, en la MISMA transacción,
-        // se registra el evento en la outbox. Ya no se descuenta stock por HTTP síncrono; un
-        // relay publica el evento a Kafka y product-service descuenta el stock de forma asíncrona.
+        // se registra el evento en la outbox. Ya no se descuenta stock por HTTP síncrono;
+        // Debezium publica el evento en Kafka y product-service descuenta el stock de forma asíncrona.
         // El resultado (éxito/fallo) vuelve por Kafka y actualiza el estado (CONFIRMED/CANCELLED).
         Invoice saved = invoiceRepository.save(invoice.withState("PENDING"));
 
@@ -60,7 +60,7 @@ public class InvoiceService implements InvoiceUseCase {
                 saved.items().stream()
                         .map(i -> new InvoiceCreatedEvent.Item(i.productId(), i.quantity()))
                         .toList());
-        outboxPort.append("INVOICE", saved.id(), "InvoiceCreated", event);
+        outboxPort.append("INVOICE", saved.id(), "invoice-created", event);
 
         return saved;
     }
@@ -114,6 +114,10 @@ public class InvoiceService implements InvoiceUseCase {
     public Invoice updateState(Long id, String state) {
         Invoice current = invoiceRepository.findById(id)
                 .orElseThrow(() -> new NotFoundException("Invoice not found: " + id));
+        // Un resultado repetido o atrasado no cambia una factura ya cerrada (p. ej. DELETED).
+        if (!"PENDING".equals(current.state())) {
+            return current;
+        }
         return invoiceRepository.save(current.withState(state));
     }
 }
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/adapter/out/persistence/OutboxJpaRepository.java`

````diff
@@ -2,10 +2,14 @@ package academy.digitallab.onlinestore.shopping.infrastructure.adapter.out.persi
 
 import academy.digitallab.onlinestore.shopping.infrastructure.adapter.out.persistence.entity.OutboxEventEntity;
 import org.springframework.data.jpa.repository.JpaRepository;
+import org.springframework.data.jpa.repository.Modifying;
+import org.springframework.data.jpa.repository.Query;
 
-import java.util.List;
+import java.time.Instant;
 
 public interface OutboxJpaRepository extends JpaRepository<OutboxEventEntity, Long> {
 
-    List<OutboxEventEntity> findTop100BySentFalseOrderByIdAsc();
+    @Modifying
+    @Query("delete from OutboxEventEntity e where e.createdAt < :limit")
+    int deleteCreatedBefore(Instant limit);
 }
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/adapter/out/persistence/entity/OutboxEventEntity.java`

````diff
@@ -11,8 +11,8 @@ import jakarta.persistence.Table;
 import java.time.Instant;
 
 /**
- * Fila de la tabla Outbox. Se escribe en la misma transacción que la factura; un relay
- * la publica a Kafka y marca {@code sent = true}.
+ * Fila de la tabla Outbox. Se escribe en la misma transacción que la factura y no se modifica:
+ * Debezium la lee del WAL y la publica en el topic que indica {@code eventType}.
  */
 @Entity
 @Table(name = "outbox_event")
@@ -37,8 +37,6 @@ public class OutboxEventEntity {
     @Column(name = "created_at")
     private Instant createdAt;
 
-    private boolean sent;
-
     public OutboxEventEntity() {
     }
 
@@ -47,7 +45,6 @@ public class OutboxEventEntity {
         this.aggregateId = aggregateId;
         this.eventType = eventType;
         this.payload = payload;
-        this.sent = false;
     }
 
     @PrePersist
@@ -76,12 +73,4 @@ public class OutboxEventEntity {
     public String getPayload() {
         return payload;
     }
-
-    public boolean isSent() {
-        return sent;
-    }
-
-    public void setSent(boolean sent) {
-        this.sent = sent;
-    }
 }
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/config/SagaConfig.java`

````diff
@@ -5,7 +5,7 @@ import org.springframework.context.annotation.Configuration;
 import org.springframework.scheduling.annotation.EnableScheduling;
 
 /**
- * Ep. 12 — habilita la mensajería de la saga (relay de outbox y listeners) solo cuando
+ * Ep. 12 — habilita la mensajería de la saga (limpieza de la outbox y listeners) solo cuando
  * {@code app.saga.enabled=true}. Así los tests que no necesitan Kafka arrancan sin él.
  */
 @Configuration
````

### `shopping-service/src/main/resources/application.yml`

````diff
@@ -39,9 +39,11 @@ server:
 app:
   saga:
     enabled: ${APP_SAGA_ENABLED:false}
-    relay-delay-ms: 1000
+    # Especial CDC — Debezium publica la outbox; aquí solo se borran los eventos antiguos
+    outbox:
+      retention: ${OUTBOX_RETENTION:7d}
+      cleanup-cron: ${OUTBOX_CLEANUP_CRON:0 0 3 * * *}
     topics:
-      invoice-created: invoice-created
       stock-processed: stock-processed
 
 # URLs de los servicios dependientes. Por defecto localhost; en Docker se sobreescriben
````

### `shopping-service/src/main/resources/data.sql`

````diff
@@ -1,14 +1,12 @@
--- Factura demo. IDs explícitos estables + reinicio de secuencia a 100 (para que las facturas
--- creadas en runtime no colisionen con la semilla).
-DELETE FROM tbl_invoice_items;
-DELETE FROM tbl_invoices;
-
+-- Factura demo. Se inserta una sola vez: las facturas reales y su numeración sobreviven a los reinicios.
+-- Si se borraran, un evento que Debezium entrega tarde podría confirmar otra factura con el mismo id.
 INSERT INTO tbl_invoices (id, number_invoice, description, customer_id, create_at, state)
-VALUES (1, '0001', 'invoice office items', 1, DATE '2018-09-05', 'CREATED');
-
-INSERT INTO tbl_invoice_items (id, invoice_id, product_id, quantity, price) VALUES (1, 1, 1, 1, 178.89);
-INSERT INTO tbl_invoice_items (id, invoice_id, product_id, quantity, price) VALUES (2, 1, 2, 2, 12.5);
-INSERT INTO tbl_invoice_items (id, invoice_id, product_id, quantity, price) VALUES (3, 1, 3, 1, 40.06);
+SELECT 1, '0001', 'invoice office items', 1, DATE '2018-09-05', 'CREATED'
+WHERE NOT EXISTS (SELECT 1 FROM tbl_invoices WHERE id = 1);
 
-ALTER TABLE tbl_invoices ALTER COLUMN id RESTART WITH 100;
-ALTER TABLE tbl_invoice_items ALTER COLUMN id RESTART WITH 100;
+INSERT INTO tbl_invoice_items (id, invoice_id, product_id, quantity, price)
+SELECT 1, 1, 1, 1, 178.89 WHERE NOT EXISTS (SELECT 1 FROM tbl_invoice_items WHERE id = 1);
+INSERT INTO tbl_invoice_items (id, invoice_id, product_id, quantity, price)
+SELECT 2, 1, 2, 2, 12.5 WHERE NOT EXISTS (SELECT 1 FROM tbl_invoice_items WHERE id = 2);
+INSERT INTO tbl_invoice_items (id, invoice_id, product_id, quantity, price)
+SELECT 3, 1, 3, 1, 40.06 WHERE NOT EXISTS (SELECT 1 FROM tbl_invoice_items WHERE id = 3);
````

### `shopping-service/src/main/resources/schema.sql`

````diff
@@ -1,6 +1,6 @@
 -- Esquema portable H2 / PostgreSQL
 CREATE TABLE IF NOT EXISTS tbl_invoices (
-    id             BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
+    id             BIGINT GENERATED BY DEFAULT AS IDENTITY (START WITH 100) PRIMARY KEY,
     number_invoice VARCHAR(255),
     description    VARCHAR(1000),
     customer_id    BIGINT,
@@ -9,7 +9,7 @@ CREATE TABLE IF NOT EXISTS tbl_invoices (
 );
 
 CREATE TABLE IF NOT EXISTS tbl_invoice_items (
-    id         BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
+    id         BIGINT GENERATED BY DEFAULT AS IDENTITY (START WITH 100) PRIMARY KEY,
     quantity   DOUBLE PRECISION,
     price      DOUBLE PRECISION,
     product_id BIGINT,
@@ -23,6 +23,6 @@ CREATE TABLE IF NOT EXISTS outbox_event (
     aggregate_id   BIGINT,
     event_type     VARCHAR(100),
     payload        VARCHAR(4000),
-    created_at     TIMESTAMP,
-    sent           BOOLEAN DEFAULT FALSE
+    created_at     TIMESTAMP
 );
+CREATE INDEX IF NOT EXISTS idx_outbox_created_at ON outbox_event (created_at);
````

### `shopping-service/src/test/java/academy/digitallab/onlinestore/shopping/ShoppingServiceIntegrationTest.java`

````diff
@@ -63,12 +63,21 @@ class ShoppingServiceIntegrationTest {
         assertThat(created.state()).isEqualTo("PENDING");
         // Se escribió un evento en la outbox en la misma transacción.
         assertThat(outboxRepository.count()).isEqualTo(outboxBefore + 1);
-        assertThat(outboxRepository.findTop100BySentFalseOrderByIdAsc())
-                .anyMatch(e -> "InvoiceCreated".equals(e.getEventType())
+        assertThat(outboxRepository.findAll())
+                .anyMatch(e -> "invoice-created".equals(e.getEventType())
                         && e.getAggregateId().equals(created.id())
                         && e.getPayload().contains("\"eventId\":\""));
     }
 
+    @Test
+    void lateStockResultDoesNotReopenClosedInvoice() {
+        Invoice created = invoiceUseCase.create(new Invoice(null, "0003", "compra", 1L, null, null,
+                List.of(new InvoiceItem(null, 1.0, 10.0, 1L, null)), null));
+        invoiceUseCase.delete(created.id());
+
+        assertThat(invoiceUseCase.updateState(created.id(), "CONFIRMED").state()).isEqualTo("DELETED");
+    }
+
     @Test
     void findByIdEnrichesUsingProductIdNotItemId() {
         // La factura demo (data.sql) tiene id=1 con ítems cuyos product_id son 1, 2 y 3.
````

## Código nuevo

### `debezium/Dockerfile`

````dockerfile
# Especial CDC — Kafka Connect con Debezium, más el agente que expone sus métricas JMX a Prometheus.
FROM quay.io/debezium/connect:3.7.1.Final
# COPY va primero para que /opt/jmx se cree con permisos normales, no con los del --chmod de ADD
COPY --chown=kafka:kafka debezium/jmx-exporter.yml /opt/jmx/config.yml
ADD --chown=kafka:kafka --chmod=644 --checksum=sha256:7d61f737fd661610ccc14aea79764faa1ea94a340cbc8f0029b3d2edea3d80c1 \
    https://repo1.maven.org/maven2/io/prometheus/jmx/jmx_prometheus_javaagent/1.0.1/jmx_prometheus_javaagent-1.0.1.jar \
    /opt/jmx/agent.jar
ENV KAFKA_OPTS="-javaagent:/opt/jmx/agent.jar=9404:/opt/jmx/config.yml"
EXPOSE 8083 9404
````

### `debezium/jmx-exporter.yml`

````yaml
# Solo lo necesario para las alertas (observability/prometheus/alerts.yml) y para ver el retraso del conector.
lowercaseOutputName: true
includeObjectNames:
  - "debezium.postgres:type=connector-metrics,context=streaming,*"
  - "kafka.connect:type=connect-worker-metrics,connector=*"
rules:
  - pattern: 'debezium.postgres<type=connector-metrics, context=streaming, server=([^,>]+).*><>(Connected|MilliSecondsBehindSource)'
    name: debezium_$2
    labels: { server: "$1" }
  - pattern: 'kafka.connect<type=connect-worker-metrics, connector=([^,>]+)><>(connector-failed-task-count|connector-running-task-count)'
    name: kafka_connect_$2
    labels: { connector: "$1" }
````

### `debezium/preparar-bd.sh`

````bash
#!/bin/sh
# Espera a que shopping-service cree su tabla outbox y prepara la base para Debezium.
set -eu
until [ "$(psql -tAc "SELECT to_regclass('public.outbox_event') IS NOT NULL")" = "t" ]; do
  echo "Esperando a que shopping-service cree outbox_event..."
  sleep 2
done
psql -v debezium_password="$DEBEZIUM_DB_PASSWORD" -v monitor_password="$MONITOR_DB_PASSWORD" -f /debezium/preparar-bd.sql
````

### `debezium/preparar-bd.sql`

````sql
-- Especial CDC — lo que Debezium necesita en shoppingdb. Se puede ejecutar las veces que haga falta.
\set ON_ERROR_STOP on
BEGIN;

-- 1. Usuarios con permisos mínimos: Debezium replica y lee la outbox; monitor solo ve estadísticas.
SELECT 'CREATE ROLE debezium' WHERE NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'debezium') \gexec
ALTER ROLE debezium WITH LOGIN REPLICATION PASSWORD :'debezium_password';
SELECT 'CREATE ROLE monitor' WHERE NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'monitor') \gexec
ALTER ROLE monitor WITH LOGIN PASSWORD :'monitor_password';
GRANT pg_monitor TO monitor;

-- 2. Paso del sondeo a CDC en bases que ya existían: se quitan los eventos ya enviados, para no
--    repetirlos, y los pendientes pasan a llamarse como su topic.
DO $$
BEGIN
    IF EXISTS (SELECT FROM information_schema.columns
               WHERE table_schema = 'public' AND table_name = 'outbox_event' AND column_name = 'sent') THEN
        DELETE FROM outbox_event WHERE sent;
        UPDATE outbox_event SET event_type = 'invoice-created' WHERE event_type = 'InvoiceCreated';
        ALTER TABLE outbox_event DROP COLUMN sent;
    END IF;
END $$;

-- 3. Latido: Debezium escribe aquí cada 10 s. Así confirma su avance aunque no haya facturas y
--    PostgreSQL puede liberar el WAL que generan las otras bases del servidor.
CREATE TABLE IF NOT EXISTS debezium_heartbeat (
    id        INT PRIMARY KEY,
    last_beat TIMESTAMPTZ NOT NULL
);

GRANT SELECT ON outbox_event TO debezium;
GRANT SELECT, INSERT, UPDATE ON debezium_heartbeat TO debezium;

-- 4. Publicación: qué tablas viajan por el WAL. Los borrados de la limpieza no se publican.
SELECT 'CREATE PUBLICATION shopping_outbox FOR TABLE outbox_event, debezium_heartbeat WITH (publish = ''insert, update'')'
WHERE NOT EXISTS (SELECT FROM pg_publication WHERE pubname = 'shopping_outbox') \gexec

COMMIT;
````

### `debezium/registrar-conector.sh`

````bash
#!/bin/bash
# Crea el conector o actualiza su configuración (PUT es idempotente) y espera a que esté en marcha.
set -euo pipefail
url="${CONNECT_URL:-http://connect:8083}/connectors/shopping-outbox"
curl -sS --fail-with-body -X PUT -H 'Content-Type: application/json' \
  --data @/debezium/shopping-outbox.json "$url/config" > /dev/null
for _ in $(seq 1 30); do
  estado=$(curl -s "$url/status")
  if [[ $estado == *'"tasks":[{'*'"state":"RUNNING"'* ]]; then echo "Conector en marcha"; exit 0; fi
  if [[ $estado == *'"state":"FAILED"'* ]]; then break; fi
  sleep 1
done
echo "El conector no arrancó: $estado" >&2
exit 1
````

### `debezium/shopping-outbox.json`

````json
{
  "connector.class": "io.debezium.connector.postgresql.PostgresConnector",
  "tasks.max": "1",

  "database.hostname": "postgres",
  "database.port": "5432",
  "database.dbname": "shoppingdb",
  "database.user": "debezium",
  "database.password": "${env:DEBEZIUM_DB_PASSWORD}",

  "plugin.name": "pgoutput",
  "slot.name": "shopping_outbox",
  "publication.name": "shopping_outbox",
  "publication.autocreate.mode": "disabled",
  "topic.prefix": "shopping",
  "table.include.list": "public.outbox_event",
  "snapshot.mode": "initial",

  "heartbeat.interval.ms": "10000",
  "heartbeat.action.query": "INSERT INTO debezium_heartbeat (id, last_beat) VALUES (1, now()) ON CONFLICT (id) DO UPDATE SET last_beat = now()",

  "key.converter": "org.apache.kafka.connect.storage.StringConverter",
  "value.converter": "org.apache.kafka.connect.storage.StringConverter",
  "topic.creation.default.partitions": "-1",
  "topic.creation.default.replication.factor": "-1",

  "transforms": "outbox",
  "transforms.outbox.type": "io.debezium.transforms.outbox.EventRouter",
  "transforms.outbox.predicate": "esOutbox",
  "transforms.outbox.table.field.event.key": "aggregate_id",
  "transforms.outbox.route.by.field": "event_type",
  "transforms.outbox.route.topic.replacement": "${routedByValue}",
  "predicates": "esOutbox",
  "predicates.esOutbox.type": "org.apache.kafka.connect.transforms.predicates.TopicNameMatches",
  "predicates.esOutbox.pattern": "shopping\\.public\\.outbox_event"
}
````

### `docs/ESPECIAL-CDC-DEBEZIUM.md`

````markdown
# Outbox con CDC: del sondeo a Debezium

En T2 · 7, `OutboxRelay` consultaba `outbox_event` cada segundo. Aquí lo sustituye Debezium, que lee el log de
transacciones de PostgreSQL (WAL) y publica cada evento en Kafka en cuanto se confirma la transacción.

```mermaid
flowchart LR
    subgraph tx["Una transacción"]
        inv[("tbl_invoices")]
        out[("outbox_event")]
    end
    shopping["shopping-service"] --> tx
    tx --> wal["WAL"]
    wal -->|"slot shopping_outbox"| connect["Kafka Connect<br/>+ Debezium"]
    connect -->|"invoice-created"| kafka{{"Kafka"}}
    kafka --> product["product-service"]
    product -->|"stock-processed"| kafka
    kafka --> shopping
```

## Por qué la outbox sigue ahí

PostgreSQL y Kafka no comparten transacción. Si el servicio guardara la factura y luego publicara en Kafka, una caída entre
los dos pasos dejaría la factura en `PENDING` para siempre. La tabla se queda; cambia quién la lee.

| | Sondeo (T2 · 7) | CDC con Debezium |
| --- | --- | --- |
| Espera | Hasta 1 segundo | Sin intervalo de sondeo |
| Consultas sin eventos nuevos | Una por segundo | Ninguna sobre la outbox |
| Varias instancias del servicio | Pueden enviar lo mismo | Un solo lector: el slot |
| Piezas que operar | Ninguna más | Kafka Connect y el slot |

Con poco volumen, el sondeo sigue siendo una opción válida.

## Qué lo hace apto para producción

| Riesgo | Qué se hace | Dónde |
| --- | --- | --- |
| Debezium se detiene y el WAL llena el disco | `max_slot_wal_keep_size=1GB` y alertas | `docker-compose.yml`, `alerts.yml` |
| Las otras bases generan WAL y `shoppingdb` no | Latido cada 10 s, que hace avanzar el slot | `shopping-outbox.json` |
| Un evento llega dos veces | `product-service` lo descarta por su `eventId` | T2 · 7 |
| Un resultado atrasado reabre una factura cerrada | Solo cambian las facturas en `PENDING` | `InvoiceService` |
| Permisos de más | Usuario `debezium` propio: replica y solo lee la outbox | `preparar-bd.sql` |
| La contraseña queda a la vista en la API de Connect | Se lee del entorno (`${env:...}`) | `shopping-outbox.json` |
| La tabla crece sin fin | `OutboxCleaner` borra cada noche lo que tiene más de 7 días | `application.yml` |
| Los reinicios borran facturas o mensajes | Semilla que se inserta una vez y volumen para Kafka | `data.sql`, `docker-compose.yml` |

## Qué cambiar al desplegar de verdad

El Compose usa un solo nodo de cada cosa. En producción:

- Tres brokers de Kafka y factor de réplica 3 en los topics de Connect y de eventos.
- Dos o más nodos de Connect con el mismo `GROUP_ID`: si cae uno, otro toma el conector.
- `DEBEZIUM_DB_PASSWORD` y `MONITOR_DB_PASSWORD` desde un gestor de secretos, y TLS en PostgreSQL y Kafka.
- La API de Connect (8083) en una red privada: no pide credenciales.
- `max_slot_wal_keep_size` según el WAL que se genera por hora y el tiempo que se quiera aguantar con Debezium caído.
- Alertmanager para enviar las alertas; aquí solo se ven en Prometheus.
- Con réplica de PostgreSQL 17, `slot.failover=true` para no perder el slot al cambiar de primario.

## Si algo falla

**Ver el estado**

```bash
curl -s localhost:8083/connectors/shopping-outbox/status
docker compose -f docker-compose.all.yml exec postgres psql -U store -d shoppingdb -c \
  "SELECT slot_name, active, wal_status, pg_size_pretty(pg_wal_lsn_diff(pg_current_wal_lsn(), restart_lsn)) FROM pg_replication_slots"
```

**Una tarea en `FAILED`:** corrige la causa y reiníciala.

```bash
curl -X POST 'localhost:8083/connectors/shopping-outbox/restart?includeTasks=true&onlyFailed=true'
```

**El slot se perdió (`wal_status = lost`):** hay que crearlo de nuevo y volver a leer la tabla. Se republican los eventos de
los últimos 7 días y `product-service` descarta los que ya procesó. Si Debezium estuvo caído más de 7 días, detén antes la
limpieza: borraría eventos sin publicar.

```bash
curl -X PUT    localhost:8083/connectors/shopping-outbox/stop
curl -X DELETE localhost:8083/connectors/shopping-outbox/offsets
docker compose -f docker-compose.all.yml exec postgres psql -U store -d shoppingdb -c \
  "SELECT pg_drop_replication_slot('shopping_outbox')"
curl -X PUT    localhost:8083/connectors/shopping-outbox/resume
```

**Si se retira Debezium:** borra también el slot. Un slot sin lector retiene WAL hasta el límite.
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/messaging/OutboxCleaner.java`

````java
package academy.digitallab.onlinestore.shopping.infrastructure.messaging;

import academy.digitallab.onlinestore.shopping.infrastructure.adapter.out.persistence.OutboxJpaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;

/**
 * Especial CDC — borra de la outbox los eventos antiguos. No publica nada: eso lo hace Debezium leyendo el WAL.
 *
 * <p>Los eventos se conservan unos días para poder recuperarse: si se pierde el slot de replicación, Debezium
 * vuelve a leer la tabla completa y product-service descarta los repetidos por su {@code eventId}.
 */
@Component
@ConditionalOnProperty(prefix = "app.saga", name = "enabled", havingValue = "true")
public class OutboxCleaner {

    private static final Logger log = LoggerFactory.getLogger(OutboxCleaner.class);

    private final OutboxJpaRepository repository;
    private final Duration retention;

    public OutboxCleaner(OutboxJpaRepository repository,
                         @Value("${app.saga.outbox.retention}") Duration retention) {
        this.repository = repository;
        this.retention = retention;
    }

    @Scheduled(cron = "${app.saga.outbox.cleanup-cron}")
    @Transactional
    public void deleteOldEvents() {
        int deleted = repository.deleteCreatedBefore(Instant.now().minus(retention));
        log.info("Outbox: {} eventos con más de {} días borrados", deleted, retention.toDays());
    }
}
````

### `shopping-service/src/test/java/academy/digitallab/onlinestore/shopping/OutboxCdcTest.java`

Tiene 159 líneas. Para verlo completo:

```bash
git show especial_cdc_final:shopping-service/src/test/java/academy/digitallab/onlinestore/shopping/OutboxCdcTest.java
```

## Probar

```bash
make up
curl -s localhost:8083/connectors/shopping-outbox/status        # connector y task en RUNNING
TOKEN=$(make -s token | sed 's/.*"access_token":"\([^"]*\)".*/\1/')
comprar() { curl -s -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{"numberInvoice":"0002","description":"compra","customerId":1,"items":[{"productId":1,"quantity":1,"price":178.89}]}' \
  http://localhost:8000/invoices; }

comprar; sleep 3
curl -s -H "Authorization: Bearer $TOKEN" http://localhost:8000/invoices     # CONFIRMED

docker compose -f docker-compose.all.yml kill connect                        # Debezium caído
comprar; sleep 3
curl -s -H "Authorization: Bearer $TOKEN" http://localhost:8000/invoices     # la nueva sigue en PENDING
docker compose -f docker-compose.all.yml start connect                       # al volver, pasa a CONFIRMED
make down
```

Resultado esperado: con Debezium caído la compra se acepta igual y espera en `PENDING`. Cuando Connect vuelve, la factura
termina en `CONFIRMED` sin hacer nada más. Si lo dejas apagado algo más de un minuto, Prometheus
(http://localhost:9090/alerts) muestra `ReplicationSlotInactive`. Los tests pasan de 17 a 19.
