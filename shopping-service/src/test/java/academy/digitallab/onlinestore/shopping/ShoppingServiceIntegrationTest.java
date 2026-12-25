package academy.digitallab.onlinestore.shopping;

import academy.digitallab.onlinestore.shopping.domain.model.Invoice;
import academy.digitallab.onlinestore.shopping.domain.model.InvoiceItem;
import academy.digitallab.onlinestore.shopping.domain.port.in.InvoiceUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test de integración de shopping con PostgreSQL real (Testcontainers).
 */
@SpringBootTest
@ActiveProfiles("postgres")
@Testcontainers
class ShoppingServiceIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine");

    @Autowired
    InvoiceUseCase invoiceUseCase;

    @Test
    void createInvoiceAssignsCreatedState() {
        Invoice created = invoiceUseCase.create(new Invoice(null, "0002", "compra", 1L, null,
                List.of(new InvoiceItem(null, 3.0, 10.0, 1L)), null));

        assertThat(created.id()).isNotNull();
        assertThat(created.state()).isEqualTo("CREATED");
    }

    @Test
    void seedInvoiceKeepsOnlyIdentifiers() {
        // La factura demo (data.sql) tiene id=1 con ítems cuyos product_id son 1, 2 y 3.
        Invoice invoice = invoiceUseCase.findById(1L);

        assertThat(invoice.customerId()).isEqualTo(1L);
        assertThat(invoice.items()).extracting(InvoiceItem::productId).containsExactlyInAnyOrder(1L, 2L, 3L);
    }
}
