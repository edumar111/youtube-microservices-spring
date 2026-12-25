package academy.digitallab.onlinestore.paymentprovider;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/** Libro de cobros del proveedor. Con la misma clave de idempotencia nunca cobra dos veces. */
@Component
public class ChargeLedger {

    private final List<Charge> charges = new CopyOnWriteArrayList<>();
    private final Map<String, Charge> byKey = new ConcurrentHashMap<>();

    public Charge charge(String reference, BigDecimal amount, String idempotencyKey) {
        if (idempotencyKey == null) {
            return newCharge(reference, amount, null);   // sin clave, cada petición es un cobro nuevo
        }
        Charge charge = byKey.computeIfAbsent(idempotencyKey, key -> newCharge(reference, amount, key));
        if (!charge.reference().equals(reference) || charge.amount().compareTo(amount) != 0) {
            throw new KeyReusedException(idempotencyKey);
        }
        return charge;
    }

    public Optional<Charge> findByKey(String idempotencyKey) {
        return Optional.ofNullable(byKey.get(idempotencyKey));
    }

    public List<Charge> findByReference(String reference) {
        return charges.stream().filter(c -> c.reference().equals(reference)).toList();
    }

    private Charge newCharge(String reference, BigDecimal amount, String key) {
        Charge charge = new Charge("ch_" + UUID.randomUUID(), reference, amount, key, Instant.now());
        charges.add(charge);
        return charge;
    }

    /** La misma clave llegó con otra referencia u otro importe: es un error de quien llama. */
    public static class KeyReusedException extends RuntimeException {
        public KeyReusedException(String key) {
            super("Idempotency-Key reused with different data: " + key);
        }
    }
}
