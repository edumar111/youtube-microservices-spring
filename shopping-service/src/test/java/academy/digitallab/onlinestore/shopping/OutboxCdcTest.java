package academy.digitallab.onlinestore.shopping;

import academy.digitallab.onlinestore.shopping.domain.model.Invoice;
import academy.digitallab.onlinestore.shopping.domain.model.InvoiceItem;
import academy.digitallab.onlinestore.shopping.domain.port.in.InvoiceUseCase;
import academy.digitallab.onlinestore.shopping.infrastructure.adapter.out.persistence.OutboxJpaRepository;
import academy.digitallab.onlinestore.shopping.infrastructure.messaging.OutboxCleaner;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.containers.Container.ExecResult;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.Network;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.ConfluentKafkaContainer;
import org.testcontainers.utility.MountableFile;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

/**
 * Especial CDC — Debezium publica la outbox leyendo el WAL. Usa PostgreSQL, Kafka y Kafka Connect reales, y los
 * mismos archivos de {@code debezium/} que se despliegan con Docker Compose.
 */
@SpringBootTest
@ActiveProfiles("postgres")
@Testcontainers
@TestPropertySource(properties = {"app.saga.enabled=true", "app.saga.outbox.cleanup-cron=-"})
class OutboxCdcTest {

    static final Network network = Network.newNetwork();
    static final MountableFile DEBEZIUM_FILES = MountableFile.forHostPath("../debezium");

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine")
            .withDatabaseName("shoppingdb").withUsername("store").withPassword("store")
            .withCommand("postgres", "-c", "wal_level=logical")
            .withCopyFileToContainer(DEBEZIUM_FILES, "/debezium")
            .withNetwork(network).withNetworkAliases("postgres");

    @Container
    static ConfluentKafkaContainer kafka = new ConfluentKafkaContainer("confluentinc/cp-kafka:7.8.1")
            .withNetwork(network).withListener("kafka:19092");

    @Container
    static GenericContainer<?> connect = new GenericContainer<>("quay.io/debezium/connect:3.7.1.Final")
            .withNetwork(network)
            .withEnv(Map.ofEntries(
                    Map.entry("BOOTSTRAP_SERVERS", "kafka:19092"),
                    Map.entry("GROUP_ID", "connect-test"),
                    Map.entry("CONFIG_STORAGE_TOPIC", "connect-configs"),
                    Map.entry("OFFSET_STORAGE_TOPIC", "connect-offsets"),
                    Map.entry("STATUS_STORAGE_TOPIC", "connect-status"),
                    Map.entry("CONNECT_CONFIG_STORAGE_REPLICATION_FACTOR", "1"),
                    Map.entry("CONNECT_OFFSET_STORAGE_REPLICATION_FACTOR", "1"),
                    Map.entry("CONNECT_STATUS_STORAGE_REPLICATION_FACTOR", "1"),
                    Map.entry("CONNECT_CONFIG_PROVIDERS", "env"),
                    Map.entry("CONNECT_CONFIG_PROVIDERS_ENV_CLASS",
                            "org.apache.kafka.common.config.provider.EnvVarConfigProvider"),
                    Map.entry("DEBEZIUM_DB_PASSWORD", "debezium"),
                    Map.entry("CONNECT_URL", "http://localhost:8083")))
            .withCopyFileToContainer(DEBEZIUM_FILES, "/debezium")
            .withExposedPorts(8083)
            .waitingFor(Wait.forHttp("/connectors"))
            .dependsOn(kafka, postgres);

    @DynamicPropertySource
    static void kafkaProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.kafka.bootstrap-servers", kafka::getBootstrapServers);
    }

    @Autowired
    InvoiceUseCase invoiceUseCase;

    @Autowired
    OutboxJpaRepository outboxRepository;

    @Autowired
    OutboxCleaner outboxCleaner;

    @Autowired
    JdbcTemplate jdbc;

    @Test
    void publishesEveryOutboxEventEvenIfConnectWasDown() throws Exception {
        try (KafkaConsumer<String, String> consumer = new KafkaConsumer<>(Map.of(
                "bootstrap.servers", kafka.getBootstrapServers(),
                "group.id", "outbox-cdc-test",
                "auto.offset.reset", "earliest",
                "metadata.max.age.ms", "1000"),
                new StringDeserializer(), new StringDeserializer())) {
            consumer.subscribe(List.of("invoice-created"));
            List<ConsumerRecord<String, String>> received = new ArrayList<>();

            // 1. Una factura creada antes de que exista el conector: llega con la lectura inicial.
            long beforeConnector = createInvoice();
            run(postgres, "psql", "-U", "store", "-d", "shoppingdb", "-v", "debezium_password=debezium",
                    "-v", "monitor_password=monitor", "-f", "/debezium/preparar-bd.sql");
            run(connect, "/debezium/registrar-conector.sh");
            awaitKeys(consumer, received, beforeConnector);

            // 2. Una factura con el conector en marcha: el payload llega como el JSON original.
            long streamed = createInvoice();
            awaitKeys(consumer, received, beforeConnector, streamed);
            assertThat(received.getLast().value()).startsWith("{").contains("\"eventId\":\"", "\"invoiceId\":" + streamed);

            // 3. La limpieza borra filas, pero no publica nada.
            jdbc.update("UPDATE outbox_event SET created_at = created_at - INTERVAL '8 days' WHERE aggregate_id = ?",
                    beforeConnector);
            outboxCleaner.deleteOldEvents();
            assertThat(outboxRepository.findAll()).extracting(e -> e.getAggregateId()).containsExactly(streamed);

            // 4. Una factura con Connect caído: PostgreSQL la conserva en el WAL y llega al volver.
            connect.stop();
            long whileDown = createInvoice();
            connect.start();
            awaitKeys(consumer, received, beforeConnector, streamed, whileDown);
        }
    }

    private long createInvoice() {
        return invoiceUseCase.create(new Invoice(null, "0002", "compra", 1L, null, null,
                List.of(new InvoiceItem(null, 1.0, 10.0, 1L, null)), null)).id();
    }

    private static void awaitKeys(KafkaConsumer<String, String> consumer, List<ConsumerRecord<String, String>> received,
                                  Long... invoiceIds) {
        await().atMost(Duration.ofSeconds(60)).untilAsserted(() -> {
            consumer.poll(Duration.ofMillis(500)).forEach(received::add);
            // Tras un corte, Debezium puede repetir un evento ya enviado. La copia es idéntica (mismo eventId), así
            // que product-service la descarta; por eso aquí se comparan los eventos distintos y su orden.
            assertThat(received.stream().map(ConsumerRecord::value).distinct()).hasSize(invoiceIds.length);
            assertThat(received.stream().map(r -> Long.valueOf(r.key())).distinct()).containsExactly(invoiceIds);
        });
    }

    private static void run(GenericContainer<?> container, String... command) throws Exception {
        ExecResult result = container.execInContainer(command);
        assertThat(result.getExitCode()).as(result.getStdout() + result.getStderr()).isZero();
    }
}
