package academy.digitallab.onlinestore.shopping.infrastructure.config;

import academy.digitallab.onlinestore.shopping.infrastructure.adapter.out.client.CustomerHttpClient;
import academy.digitallab.onlinestore.shopping.infrastructure.adapter.out.client.ProductHttpClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

/**
 * Construye los HTTP Interfaces con RestClient. Las URLs se resuelven por configuración
 * (perfil local → localhost; en Docker → DNS de los contenedores vía variables de entorno).
 */
@Configuration
public class HttpClientConfig {

    private <T> T createClient(String baseUrl, Class<T> clientType) {
        RestClient restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
        return HttpServiceProxyFactory.builderFor(RestClientAdapter.create(restClient))
                .build()
                .createClient(clientType);
    }

    @Bean
    ProductHttpClient productHttpClient(@Value("${clients.product.url}") String baseUrl) {
        return createClient(baseUrl, ProductHttpClient.class);
    }

    @Bean
    CustomerHttpClient customerHttpClient(@Value("${clients.customer.url}") String baseUrl) {
        return createClient(baseUrl, CustomerHttpClient.class);
    }
}
