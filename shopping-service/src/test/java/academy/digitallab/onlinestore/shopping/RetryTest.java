package academy.digitallab.onlinestore.shopping;

import academy.digitallab.onlinestore.shopping.domain.model.Product;
import academy.digitallab.onlinestore.shopping.domain.port.out.CustomerClientPort;
import academy.digitallab.onlinestore.shopping.domain.port.out.ProductClientPort;
import academy.digitallab.onlinestore.shopping.infrastructure.adapter.out.client.CustomerHttpClient;
import academy.digitallab.onlinestore.shopping.infrastructure.adapter.out.client.ProductHttpClient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Compara los dos retries: ambos hacen 3 intentos, pero solo Resilience4j degrada la respuesta.
 * Usa H2 (perfil local) para no depender de Docker.
 */
@SpringBootTest
@ActiveProfiles("local")
class RetryTest {

    @Autowired
    ProductClientPort productClient;

    @Autowired
    CustomerClientPort customerClient;

    @MockitoBean
    ProductHttpClient productHttpClient;

    @MockitoBean
    CustomerHttpClient customerHttpClient;

    @Test
    void resilience4jRetriesAndThenFallsBack() {
        when(productHttpClient.getProduct(99L)).thenThrow(new RuntimeException("connection refused"));

        Product result = productClient.getProduct(99L);

        assertThat(result.name()).isEqualTo("unavailable");
        verify(productHttpClient, times(3)).getProduct(99L);
    }

    @Test
    void nativeRetryRetriesAndThenPropagatesTheError() {
        when(customerHttpClient.getCustomer(99L)).thenThrow(new RuntimeException("connection refused"));

        assertThatThrownBy(() -> customerClient.getCustomer(99L)).hasMessage("connection refused");

        verify(customerHttpClient, times(3)).getCustomer(99L);
    }
}
