package academy.digitallab.onlinestore.shopping.infrastructure.adapter.out.client;

import academy.digitallab.onlinestore.shopping.domain.model.Customer;
import academy.digitallab.onlinestore.shopping.domain.port.out.CustomerClientPort;
import org.springframework.stereotype.Component;

/**
 * Adaptador de salida hacia customer-service sobre el HTTP Interface.
 */
@Component
public class CustomerClientAdapter implements CustomerClientPort {

    private final CustomerHttpClient httpClient;

    public CustomerClientAdapter(CustomerHttpClient httpClient) {
        this.httpClient = httpClient;
    }

    @Override
    public Customer getCustomer(Long id) {
        return httpClient.getCustomer(id);
    }
}
