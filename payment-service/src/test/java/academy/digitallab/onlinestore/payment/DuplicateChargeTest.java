package academy.digitallab.onlinestore.payment;

import academy.digitallab.onlinestore.payment.domain.model.PaymentStatus;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.TestPropertySource;

import static org.assertj.core.api.Assertions.assertThat;

/** El error que enseña el episodio: sin clave, reintentar tras perder la respuesta cobra dos veces. */
@TestPropertySource(properties = "app.idempotency.enabled=false")
class DuplicateChargeTest extends AbstractPaymentTest {

    @Test
    void retryWithoutKeyChargesTwice() {
        provider.loseNext.set(1);

        assertThat(payments.pay(1L).status()).isEqualTo(PaymentStatus.APPROVED);

        assertThat(provider.keysReceived).containsExactly("null", "null");
        assertThat(provider.charges).hasSize(2);
    }
}
