package academy.digitallab.onlinestore.shopping;

import academy.digitallab.onlinestore.shopping.domain.model.Customer;
import academy.digitallab.onlinestore.shopping.domain.model.Invoice;
import academy.digitallab.onlinestore.shopping.domain.model.InvoiceItem;
import academy.digitallab.onlinestore.shopping.domain.model.Product;
import academy.digitallab.onlinestore.shopping.domain.port.in.InvoiceUseCase;
import academy.digitallab.onlinestore.shopping.domain.port.out.CustomerClientPort;
import academy.digitallab.onlinestore.shopping.domain.port.out.ProductClientPort;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Test de integración de shopping con PostgreSQL real (Testcontainers). Los puertos hacia
 * product-service y customer-service se mockean para no depender de otros servicios.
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

    @MockitoBean
    ProductClientPort productClient;

    @MockitoBean
    CustomerClientPort customerClient;

    @Test
    void createInvoiceDiscountsStockOfEachItem() {
        Invoice created = invoiceUseCase.create(newInvoice("0002"));

        assertThat(created.id()).isNotNull();
        assertThat(created.state()).isEqualTo("CREATED");
        verify(productClient).updateStock(1L, 3.0);
    }

    /** Deja a la vista la inconsistencia: el stock no se descontó, pero la factura existe. */
    @Test
    void invoiceSurvivesWhenStockDiscountFails() {
        when(productClient.updateStock(any(), any())).thenThrow(new RuntimeException("connection refused"));

        assertThatThrownBy(() -> invoiceUseCase.create(newInvoice("0003"))).hasMessage("connection refused");

        assertThat(invoiceUseCase.findAll()).extracting(Invoice::numberInvoice).contains("0003");
    }

    private static Invoice newInvoice(String number) {
        return new Invoice(null, number, "compra", 1L, null, null,
                List.of(new InvoiceItem(null, 3.0, 10.0, 1L, null)), null);
    }

    @Test
    void findByIdEnrichesUsingProductIdNotItemId() {
        // La factura demo (data.sql) tiene id=1 con ítems cuyos product_id son 1, 2 y 3.
        when(customerClient.getCustomer(1L)).thenReturn(new Customer(1L, "Andrés", "Guzmán", "a@b.com"));
        when(productClient.getProduct(any())).thenReturn(new Product(0L, "p", "d", 1.0, 1.0));

        Invoice invoice = invoiceUseCase.findById(1L);

        assertThat(invoice.customer()).isNotNull();
        assertThat(invoice.items()).allSatisfy(item -> assertThat(item.product()).isNotNull());

        // FIX del bug: se consulta por product_id (1,2,3), nunca por el id del ítem.
        verify(productClient).getProduct(1L);
        verify(productClient).getProduct(2L);
        verify(productClient).getProduct(3L);
    }
}
