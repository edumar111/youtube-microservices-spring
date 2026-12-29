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
