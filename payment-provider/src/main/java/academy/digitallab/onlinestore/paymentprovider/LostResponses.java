package academy.digitallab.onlinestore.paymentprovider;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * El fallo del episodio: el cobro ya está hecho, pero la respuesta llega tan tarde que quien llama
 * ya se rindió por timeout. Afecta a las próximas N peticiones de cobro.
 */
@Component
public class LostResponses {

    private static final Logger log = LoggerFactory.getLogger(LostResponses.class);

    private final AtomicInteger remaining = new AtomicInteger();
    private final Duration delay;

    public LostResponses(@Value("${simulator.response-delay}") Duration delay) {
        this.delay = delay;
    }

    public void loseNext(int times) {
        remaining.set(times);
    }

    void maybeLose(Charge charge) {
        if (remaining.getAndUpdate(n -> Math.max(0, n - 1)) == 0) {
            return;
        }
        log.warn("Cobro {} hecho, pero su respuesta se pierde", charge.id());
        try {
            Thread.sleep(delay);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
