package academy.digitallab.onlinestore.payment;

import academy.digitallab.onlinestore.payment.domain.model.Invoice;
import academy.digitallab.onlinestore.payment.domain.port.in.PaymentUseCase;
import academy.digitallab.onlinestore.payment.domain.port.out.InvoiceClientPort;
import academy.digitallab.onlinestore.payment.infrastructure.adapter.out.persistence.PaymentJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.containers.PostgreSQLContainer;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

/** PostgreSQL real, proveedor por HTTP real y shopping-service simulado. La tarea periódica no se ejecuta sola. */
@SpringBootTest(properties = {
        "clients.provider.read-timeout=500ms",
        "app.reconciliation.delay=1h",
        "app.reconciliation.min-age=0s"})
@ActiveProfiles("postgres")
abstract class AbstractPaymentTest {

    @ServiceConnection
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine");
    static final FakeProvider provider = new FakeProvider();

    static {
        postgres.start();   // uno para todas las clases de test; Testcontainers lo elimina al terminar
    }

    @DynamicPropertySource
    static void providerUrl(DynamicPropertyRegistry registry) {
        registry.add("clients.provider.url", provider::url);
    }

    @MockitoBean
    InvoiceClientPort invoiceClient;
    @Autowired
    PaymentUseCase payments;
    @Autowired
    PaymentJpaRepository repository;

    @BeforeEach
    void reset() {
        repository.deleteAll();
        provider.reset();
        givenInvoice("CONFIRMED");
    }

    void givenInvoice(String state) {
        when(invoiceClient.getInvoice(anyLong())).thenAnswer(call -> new Invoice(call.getArgument(0), state,
                List.of(new Invoice.Item(new BigDecimal("2.0"), new BigDecimal("10.25")))));
    }
}
