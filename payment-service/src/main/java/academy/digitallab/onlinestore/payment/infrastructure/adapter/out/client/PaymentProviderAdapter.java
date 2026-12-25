package academy.digitallab.onlinestore.payment.infrastructure.adapter.out.client;

import academy.digitallab.onlinestore.payment.domain.exception.ProviderNoResponseException;
import academy.digitallab.onlinestore.payment.domain.model.Payment;
import academy.digitallab.onlinestore.payment.domain.port.out.PaymentProviderPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

import java.util.Optional;
import java.util.function.Supplier;

/**
 * Llama al proveedor con el retry nativo de Spring 7. Los reintentos usan siempre la clave del pago, así
 * que el proveedor devuelve el cobro original en vez de cobrar otra vez.
 *
 * <p>Con {@code app.idempotency.enabled=false} la clave no se envía y cada reintento es un cobro nuevo:
 * es el error que enseña el episodio.
 */
@Component
public class PaymentProviderAdapter implements PaymentProviderPort {

    private final ProviderHttpClient httpClient;
    private final boolean idempotencyEnabled;

    public PaymentProviderAdapter(ProviderHttpClient httpClient,
                                  @Value("${app.idempotency.enabled}") boolean idempotencyEnabled) {
        this.httpClient = httpClient;
        this.idempotencyEnabled = idempotencyEnabled;
    }

    @Override
    @Retryable(includes = ProviderNoResponseException.class, maxRetries = 2, delay = 200)
    public String charge(Payment payment) {
        String key = idempotencyEnabled ? payment.idempotencyKey() : null;
        var request = new ProviderHttpClient.ChargeRequest("invoice-" + payment.invoiceId(), payment.amount());
        return call(() -> httpClient.charge(key, request).id());
    }

    @Override
    public Optional<String> findCharge(Payment payment) {
        return call(() -> {
            try {
                return Optional.of(httpClient.findByKey(payment.idempotencyKey()).id());
            } catch (HttpClientErrorException.NotFound e) {
                return Optional.empty();
            }
        });
    }

    private static <T> T call(Supplier<T> request) {
        try {
            return request.get();
        } catch (HttpClientErrorException e) {
            throw e;   // un 4xx es una respuesta clara: el proveedor no cobró
        } catch (RestClientException e) {
            // Timeout, conexión cortada, 5xx o respuesta ilegible: puede que haya cobrado y puede que no
            throw new ProviderNoResponseException("payment-provider did not answer", e);
        }
    }
}
