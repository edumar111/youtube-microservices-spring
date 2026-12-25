package academy.digitallab.onlinestore.payment.infrastructure.config;

import academy.digitallab.onlinestore.payment.infrastructure.adapter.out.client.InvoiceHttpClient;
import academy.digitallab.onlinestore.payment.infrastructure.adapter.out.client.ProviderHttpClient;
import io.micrometer.observation.ObservationRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

import java.time.Duration;

/** HTTP Interfaces con RestClient, timeouts y tracing. */
@Configuration
public class HttpClientConfig {

    @Bean
    InvoiceHttpClient invoiceHttpClient(@Value("${clients.shopping.url}") String url,
                                        @Value("${clients.shopping.read-timeout}") Duration readTimeout,
                                        ObservationRegistry registry) {
        RestClient client = builder(url, readTimeout, registry)
                .requestInterceptor(new BearerTokenRelayInterceptor())
                .build();
        return proxy(client, InvoiceHttpClient.class);
    }

    @Bean
    ProviderHttpClient providerHttpClient(@Value("${clients.provider.url}") String url,
                                          @Value("${clients.provider.read-timeout}") Duration readTimeout,
                                          ObservationRegistry registry) {
        return proxy(builder(url, readTimeout, registry).build(), ProviderHttpClient.class);
    }

    private static RestClient.Builder builder(String url, Duration readTimeout, ObservationRegistry registry) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(2));
        requestFactory.setReadTimeout(readTimeout);
        return RestClient.builder().baseUrl(url).requestFactory(requestFactory).observationRegistry(registry);
    }

    private static <T> T proxy(RestClient client, Class<T> type) {
        return HttpServiceProxyFactory.builderFor(RestClientAdapter.create(client)).build().createClient(type);
    }
}
