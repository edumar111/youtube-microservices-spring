package academy.digitallab.onlinestore.shopping.infrastructure.adapter.out.client;

import academy.digitallab.onlinestore.shopping.domain.model.Customer;
import academy.digitallab.onlinestore.shopping.domain.port.out.CustomerClientPort;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Component;

/**
 * Adaptador de salida hacia customer-service sobre el HTTP Interface.
 *
 * <p>Usa el retry <b>nativo de Spring 7</b> para compararlo con el de Resilience4j que lleva
 * {@link ProductClientAdapter}: no necesita dependencias, pero no ofrece fallback. Si se agotan
 * los intentos, el error original llega a quien hizo la llamada.
 */
@Component
public class CustomerClientAdapter implements CustomerClientPort {

    private final CustomerHttpClient httpClient;

    public CustomerClientAdapter(CustomerHttpClient httpClient) {
        this.httpClient = httpClient;
    }

    // maxRetries = 2 son 3 intentos en total: el mismo comportamiento que max-attempts: 3.
    @Override
    @Retryable(maxRetries = 2, delay = 300)
    public Customer getCustomer(Long id) {
        return httpClient.getCustomer(id);
    }
}
