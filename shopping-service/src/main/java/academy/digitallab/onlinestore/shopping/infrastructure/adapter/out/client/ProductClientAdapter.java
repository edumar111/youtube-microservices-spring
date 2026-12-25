package academy.digitallab.onlinestore.shopping.infrastructure.adapter.out.client;

import academy.digitallab.onlinestore.shopping.domain.model.Product;
import academy.digitallab.onlinestore.shopping.domain.port.out.ProductClientPort;
import org.springframework.stereotype.Component;

/**
 * Adaptador de salida hacia product-service sobre el HTTP Interface.
 *
 * <p>Todavía sin protección: si product-service no responde, el error llega tal cual a la factura.
 */
@Component
public class ProductClientAdapter implements ProductClientPort {

    private final ProductHttpClient httpClient;

    public ProductClientAdapter(ProductHttpClient httpClient) {
        this.httpClient = httpClient;
    }

    @Override
    public Product getProduct(Long id) {
        return httpClient.getProduct(id);
    }

    @Override
    public Product updateStock(Long id, Double quantity) {
        return httpClient.updateStock(id, quantity);
    }
}
