package academy.digitallab.onlinestore.paymentprovider;

import java.math.BigDecimal;
import java.time.Instant;

/** Un cobro ya hecho: el dinero salió de la cuenta del cliente. */
public record Charge(String id, String reference, BigDecimal amount, String idempotencyKey, Instant createdAt) {
}
