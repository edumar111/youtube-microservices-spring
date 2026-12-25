package academy.digitallab.onlinestore.payment;

import academy.digitallab.onlinestore.payment.domain.exception.InvoiceNotPayableException;
import academy.digitallab.onlinestore.payment.domain.model.Payment;
import academy.digitallab.onlinestore.payment.domain.model.PaymentStatus;
import org.junit.jupiter.api.Test;

import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** PAY-017 — pase lo que pase con la respuesta, un solo cobro. */
class PaymentIdempotencyTest extends AbstractPaymentTest {

    @Test
    void lostResponseIsRetriedWithTheSameKeyAndChargesOnce() {
        provider.loseNext.set(1);

        Payment payment = payments.pay(1L);

        assertThat(payment.status()).isEqualTo(PaymentStatus.APPROVED);
        assertThat(payment.amount()).isEqualByComparingTo("20.50");
        assertThat(provider.keysReceived).containsExactly(payment.idempotencyKey(), payment.idempotencyKey());
        assertThat(provider.charges).containsExactly(payment.chargeId());
    }

    @Test
    void withoutAnyResponseThePaymentIsUnknownUntilReconciled() {
        provider.loseNext.set(3);   // el intento original y los dos reintentos

        Payment payment = payments.pay(1L);
        assertThat(payment.status()).isEqualTo(PaymentStatus.UNKNOWN);

        payments.reconcile();

        Payment resolved = payments.findById(payment.id());
        assertThat(resolved.status()).isEqualTo(PaymentStatus.APPROVED);
        assertThat(provider.charges).containsExactly(resolved.chargeId());
        assertThat(provider.keysReceived).hasSize(3);   // la reconciliación consultó, no volvió a cobrar
    }

    @Test
    void payingTheSameInvoiceTwiceReturnsTheSamePayment() {
        Payment first = payments.pay(1L);
        Payment second = payments.pay(1L);

        assertThat(second.id()).isEqualTo(first.id());
        assertThat(provider.charges).hasSize(1);
    }

    @Test
    void simultaneousRequestsChargeOnce() throws Exception {
        CountDownLatch start = new CountDownLatch(1);
        Callable<Payment> request = () -> {
            start.await();
            return payments.pay(1L);
        };
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            var futures = IntStream.range(0, 8).mapToObj(i -> executor.submit(request)).toList();
            start.countDown();
            for (var future : futures) {
                assertThat(future.get().invoiceId()).isEqualTo(1L);
            }
        }
        assertThat(repository.count()).isEqualTo(1);
        assertThat(provider.charges).hasSize(1);
    }

    @Test
    void onlyConfirmedInvoicesArePaid() {
        givenInvoice("CANCELLED");

        assertThatThrownBy(() -> payments.pay(1L)).isInstanceOf(InvoiceNotPayableException.class);
        assertThat(repository.count()).isZero();
        assertThat(provider.charges).isEmpty();
    }
}
