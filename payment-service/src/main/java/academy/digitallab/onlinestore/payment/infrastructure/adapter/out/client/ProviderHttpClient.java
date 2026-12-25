package academy.digitallab.onlinestore.payment.infrastructure.adapter.out.client;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.PostExchange;

import java.math.BigDecimal;

/** HTTP Interface del proveedor de pagos. */
public interface ProviderHttpClient {

    record ChargeRequest(String reference, BigDecimal amount) {
    }

    record ChargeResponse(String id) {
    }

    /** Si {@code key} es null, la cabecera no se envía. */
    @PostExchange("/charges")
    ChargeResponse charge(@RequestHeader(name = "Idempotency-Key", required = false) String key,
                          @RequestBody ChargeRequest request);

    @GetExchange("/charges/by-key/{key}")
    ChargeResponse findByKey(@PathVariable String key);
}
