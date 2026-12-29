# Especial CDC — Kafka Connect con Debezium, más el agente que expone sus métricas JMX a Prometheus.
FROM quay.io/debezium/connect:3.7.1.Final
# COPY va primero para que /opt/jmx se cree con permisos normales, no con los del --chmod de ADD
COPY --chown=kafka:kafka debezium/jmx-exporter.yml /opt/jmx/config.yml
ADD --chown=kafka:kafka --chmod=644 --checksum=sha256:7d61f737fd661610ccc14aea79764faa1ea94a340cbc8f0029b3d2edea3d80c1 \
    https://repo1.maven.org/maven2/io/prometheus/jmx/jmx_prometheus_javaagent/1.0.1/jmx_prometheus_javaagent-1.0.1.jar \
    /opt/jmx/agent.jar
ENV KAFKA_OPTS="-javaagent:/opt/jmx/agent.jar=9404:/opt/jmx/config.yml"
EXPOSE 8083 9404
