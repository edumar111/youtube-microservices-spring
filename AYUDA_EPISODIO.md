# T2 · 8 — Métricas y alertas

- Rama base: `t2_episodio_08_base`
- Rama final: `t2_episodio_08_final`

## Objetivo

Publicar las métricas de los tres servicios en `/actuator/prometheus`, leerlas con Prometheus, definir alertas y mostrarlas
en un dashboard de Grafana que se carga solo.

> Los comentarios `Ep. N` del código usan la numeración original del curso, que no coincide con la de los videos.

## Cómo usar

```bash
git checkout t2_episodio_08_base                    # el proyecto al empezar el video
git diff t2_episodio_08_base..t2_episodio_08_final                # todo lo que cambia
git checkout t2_episodio_08_final                   # el proyecto al terminar
```

## Archivos

| Estado | Archivo | Añadidas | Quitadas |
| --- | --- | ---: | ---: |
| modificado | `customer-service/pom.xml` | 5 | 1 |
| modificado | `customer-service/src/main/java/academy/digitallab/onlinestore/customer/infrastructure/config/SecurityConfig.java` | 1 | 1 |
| modificado | `customer-service/src/main/resources/application.yml` | 1 | 1 |
| modificado | `docker-compose.observability.yml` | 27 | 2 |
| nuevo | `observability/grafana/dashboards/microservices-overview.json` | 44 | 0 |
| nuevo | `observability/grafana/provisioning/dashboards/dashboards.yml` | 10 | 0 |
| nuevo | `observability/grafana/provisioning/datasources/datasource.yml` | 8 | 0 |
| nuevo | `observability/prometheus/alerts.yml` | 21 | 0 |
| nuevo | `observability/prometheus/prometheus.yml` | 21 | 0 |
| modificado | `product-service/pom.xml` | 5 | 1 |
| modificado | `product-service/src/main/java/academy/digitallab/onlinestore/product/infrastructure/config/SecurityConfig.java` | 1 | 1 |
| modificado | `product-service/src/main/resources/application.yml` | 1 | 1 |
| modificado | `shopping-service/pom.xml` | 5 | 1 |
| modificado | `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/config/SecurityConfig.java` | 1 | 1 |
| modificado | `shopping-service/src/main/resources/application.yml` | 1 | 1 |

## Código que se modifica

### `customer-service/pom.xml`

````diff
@@ -47,7 +47,11 @@
             <groupId>io.opentelemetry</groupId>
             <artifactId>opentelemetry-exporter-otlp</artifactId>
         </dependency>
-<!-- Ep. 11: validación de JWT como OAuth2 Resource Server -->
+<!-- Ep. 13: métricas para Prometheus -->
+        <dependency>
+            <groupId>io.micrometer</groupId>
+            <artifactId>micrometer-registry-prometheus</artifactId>
+        </dependency><!-- Ep. 11: validación de JWT como OAuth2 Resource Server -->
         <dependency>
             <groupId>org.springframework.boot</groupId>
             <artifactId>spring-boot-starter-oauth2-resource-server</artifactId>
````

### `customer-service/src/main/java/academy/digitallab/onlinestore/customer/infrastructure/config/SecurityConfig.java`

````diff
@@ -20,7 +20,7 @@ public class SecurityConfig {
                 .csrf(csrf -> csrf.disable())
                 .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))  // la consola H2 usa frames
                 .authorizeHttpRequests(auth -> auth
-                        .requestMatchers("/actuator/**").permitAll()  // dev: health y métricas públicas
+                        .requestMatchers("/actuator/**").permitAll()  // dev: métricas/health públicas para Prometheus
                         .requestMatchers("/h2-console/**").permitAll()  // solo existe en el perfil local
                         .anyRequest().authenticated())
                 .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()));
````

### `customer-service/src/main/resources/application.yml`

````diff
@@ -37,7 +37,7 @@ management:
   endpoints:
     web:
       exposure:
-        include: health,info,metrics
+        include: health,info,metrics,prometheus
   endpoint:
     health:
       probes:
````

### `docker-compose.observability.yml`

````diff
@@ -1,6 +1,6 @@
-# Ep. 10 — Observabilidad: Jaeger (trazas).
+# Ep. 10 + 13 — Observabilidad: Jaeger (trazas) + Prometheus (métricas) + Grafana (dashboards).
 #   docker compose -f docker-compose.yml -f docker-compose.observability.yml up -d
-# UI: Jaeger http://localhost:16686
+# UIs: Jaeger http://localhost:16686 · Prometheus http://localhost:9090 · Grafana http://localhost:3000 (admin/admin)
 services:
   jaeger:
     image: jaegertracing/all-in-one:1.62.0
@@ -11,6 +11,31 @@ services:
       - "4317:4317"     # OTLP gRPC
       - "4318:4318"     # OTLP HTTP
 
+  # Ep. 13 — Prometheus
+  prometheus:
+    image: prom/prometheus:v3.5.0
+    command:
+      - --config.file=/etc/prometheus/prometheus.yml
+    volumes:
+      - ./observability/prometheus/prometheus.yml:/etc/prometheus/prometheus.yml:ro
+      - ./observability/prometheus/alerts.yml:/etc/prometheus/alerts.yml:ro
+    ports:
+      - "9090:9090"
+
+  # Ep. 13 — Grafana (datasource y dashboard provisionados)
+  grafana:
+    image: grafana/grafana:11.4.0
+    environment:
+      GF_SECURITY_ADMIN_USER: admin
+      GF_SECURITY_ADMIN_PASSWORD: admin
+    volumes:
+      - ./observability/grafana/provisioning:/etc/grafana/provisioning:ro
+      - ./observability/grafana/dashboards:/var/lib/grafana/dashboards:ro
+    ports:
+      - "3000:3000"
+    depends_on:
+      - prometheus
+
   product-service:
     environment:
       OTEL_EXPORTER_OTLP_ENDPOINT: http://jaeger:4318
````

### `product-service/pom.xml`

````diff
@@ -47,7 +47,11 @@
             <groupId>io.opentelemetry</groupId>
             <artifactId>opentelemetry-exporter-otlp</artifactId>
         </dependency>
-<!-- Ep. 11: validación de JWT como OAuth2 Resource Server -->
+<!-- Ep. 13: métricas para Prometheus -->
+        <dependency>
+            <groupId>io.micrometer</groupId>
+            <artifactId>micrometer-registry-prometheus</artifactId>
+        </dependency><!-- Ep. 11: validación de JWT como OAuth2 Resource Server -->
         <dependency>
             <groupId>org.springframework.boot</groupId>
             <artifactId>spring-boot-starter-oauth2-resource-server</artifactId>
````

### `product-service/src/main/java/academy/digitallab/onlinestore/product/infrastructure/config/SecurityConfig.java`

````diff
@@ -21,7 +21,7 @@ public class SecurityConfig {
                 .csrf(csrf -> csrf.disable())
                 .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))  // la consola H2 usa frames
                 .authorizeHttpRequests(auth -> auth
-                        .requestMatchers("/actuator/**").permitAll()  // dev: health y métricas públicas
+                        .requestMatchers("/actuator/**").permitAll()  // dev: métricas/health públicas para Prometheus
                         .requestMatchers("/h2-console/**").permitAll()  // solo existe en el perfil local
                         .anyRequest().authenticated())
                 .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()));
````

### `product-service/src/main/resources/application.yml`

````diff
@@ -62,7 +62,7 @@ management:
   endpoints:
     web:
       exposure:
-        include: health,info,metrics
+        include: health,info,metrics,prometheus
   endpoint:
     health:
       probes:
````

### `shopping-service/pom.xml`

````diff
@@ -47,7 +47,11 @@
             <groupId>io.opentelemetry</groupId>
             <artifactId>opentelemetry-exporter-otlp</artifactId>
         </dependency>
-<!-- Ep. 11: validación de JWT como OAuth2 Resource Server -->
+<!-- Ep. 13: métricas para Prometheus -->
+        <dependency>
+            <groupId>io.micrometer</groupId>
+            <artifactId>micrometer-registry-prometheus</artifactId>
+        </dependency><!-- Ep. 11: validación de JWT como OAuth2 Resource Server -->
         <dependency>
             <groupId>org.springframework.boot</groupId>
             <artifactId>spring-boot-starter-oauth2-resource-server</artifactId>
````

### `shopping-service/src/main/java/academy/digitallab/onlinestore/shopping/infrastructure/config/SecurityConfig.java`

````diff
@@ -20,7 +20,7 @@ public class SecurityConfig {
                 .csrf(csrf -> csrf.disable())
                 .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))  // la consola H2 usa frames
                 .authorizeHttpRequests(auth -> auth
-                        .requestMatchers("/actuator/**").permitAll()  // dev: health y métricas públicas
+                        .requestMatchers("/actuator/**").permitAll()  // dev: métricas/health públicas para Prometheus
                         .requestMatchers("/h2-console/**").permitAll()  // solo existe en el perfil local
                         .anyRequest().authenticated())
                 .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()));
````

### `shopping-service/src/main/resources/application.yml`

````diff
@@ -100,7 +100,7 @@ management:
   endpoints:
     web:
       exposure:
-        include: health,info,metrics,circuitbreakers,circuitbreakerevents
+        include: health,info,metrics,prometheus,circuitbreakers,circuitbreakerevents
   endpoint:
     health:
       probes:
````

## Código nuevo

### `observability/grafana/dashboards/microservices-overview.json`

````json
{
  "annotations": { "list": [] },
  "editable": true,
  "schemaVersion": 39,
  "title": "Online Store — Overview",
  "tags": ["spring-boot", "digitallab"],
  "time": { "from": "now-30m", "to": "now" },
  "timezone": "",
  "panels": [
    {
      "type": "stat",
      "title": "Servicios up",
      "gridPos": { "h": 6, "w": 8, "x": 0, "y": 0 },
      "datasource": { "type": "prometheus", "uid": "prometheus" },
      "targets": [
        { "expr": "sum(up)", "legendFormat": "up" }
      ]
    },
    {
      "type": "timeseries",
      "title": "HTTP requests (rate 1m)",
      "gridPos": { "h": 8, "w": 16, "x": 8, "y": 0 },
      "datasource": { "type": "prometheus", "uid": "prometheus" },
      "targets": [
        {
          "expr": "sum by (job) (rate(http_server_requests_seconds_count[1m]))",
          "legendFormat": "{{job}}"
        }
      ]
    },
    {
      "type": "timeseries",
      "title": "JVM memory used",
      "gridPos": { "h": 8, "w": 24, "x": 0, "y": 8 },
      "datasource": { "type": "prometheus", "uid": "prometheus" },
      "targets": [
        {
          "expr": "sum by (job) (jvm_memory_used_bytes)",
          "legendFormat": "{{job}}"
        }
      ]
    }
  ]
}
````

### `observability/grafana/provisioning/dashboards/dashboards.yml`

````yaml
apiVersion: 1
providers:
  - name: default
    orgId: 1
    folder: ''
    type: file
    disableDeletion: false
    editable: true
    options:
      path: /var/lib/grafana/dashboards
````

### `observability/grafana/provisioning/datasources/datasource.yml`

````yaml
apiVersion: 1
datasources:
  - name: Prometheus
    uid: prometheus
    type: prometheus
    access: proxy
    url: http://prometheus:9090
    isDefault: true
````

### `observability/prometheus/alerts.yml`

````yaml
# Ep. 13 — Reglas de alerta de ejemplo (Prometheus evalúa; para notificar se añade Alertmanager).
groups:
  - name: microservices
    rules:
      - alert: InstanceDown
        expr: up == 0
        for: 1m
        labels:
          severity: critical
        annotations:
          summary: "Servicio caído: {{ $labels.job }}"
          description: "{{ $labels.instance }} no responde al scrape desde hace más de 1 minuto."

      - alert: HighHttpServerErrors
        expr: sum by (job) (rate(http_server_requests_seconds_count{status=~"5.."}[5m])) > 1
        for: 2m
        labels:
          severity: warning
        annotations:
          summary: "Errores 5xx elevados en {{ $labels.job }}"
          description: "Más de 1 req/s con estado 5xx en los últimos 5 minutos."
````

### `observability/prometheus/prometheus.yml`

````yaml
# Ep. 13 — Prometheus: scrapea las métricas de Micrometer expuestas en /actuator/prometheus.
global:
  scrape_interval: 10s
  evaluation_interval: 10s

rule_files:
  - /etc/prometheus/alerts.yml

scrape_configs:
  - job_name: product-service
    metrics_path: /actuator/prometheus
    static_configs:
      - targets: ['product-service:8091']
  - job_name: customer-service
    metrics_path: /actuator/prometheus
    static_configs:
      - targets: ['customer-service:8092']
  - job_name: shopping-service
    metrics_path: /actuator/prometheus
    static_configs:
      - targets: ['shopping-service:8093']
````

## Probar

```bash
docker compose -f docker-compose.yml -f docker-compose.kong.yml -f docker-compose.observability.yml up --build -d
open http://localhost:9090/targets                 # los 3 servicios en UP
open http://localhost:9090/alerts
open http://localhost:3000                         # Grafana: admin / admin
docker compose stop customer-service               # espera un poco más de un minuto y mira las alertas
docker compose -f docker-compose.yml -f docker-compose.kong.yml -f docker-compose.observability.yml down -v
```

Resultado esperado: los tres targets en `UP`. Al apagar Customer, la alerta `InstanceDown` se activa.
