package academy.digitallab.onlinestore.paymentprovider;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ChargeLedgerTest {

    private final ChargeLedger ledger = new ChargeLedger();

    @Test
    void sameKeyReturnsTheOriginalCharge() {
        Charge first = ledger.charge("invoice-1", new BigDecimal("10.00"), "k1");
        Charge second = ledger.charge("invoice-1", new BigDecimal("10.0"), "k1");

        assertThat(second).isEqualTo(first);
        assertThat(ledger.findByReference("invoice-1")).hasSize(1);
    }

    @Test
    void withoutKeyEveryRequestIsANewCharge() {
        ledger.charge("invoice-1", BigDecimal.TEN, null);
        ledger.charge("invoice-1", BigDecimal.TEN, null);

        assertThat(ledger.findByReference("invoice-1")).hasSize(2);
    }

    @Test
    void sameKeyWithAnotherAmountIsRejected() {
        ledger.charge("invoice-1", BigDecimal.TEN, "k1");

        assertThatThrownBy(() -> ledger.charge("invoice-1", BigDecimal.ONE, "k1"))
                .isInstanceOf(ChargeLedger.KeyReusedException.class);
        assertThat(ledger.findByReference("invoice-1")).hasSize(1);
    }
}
