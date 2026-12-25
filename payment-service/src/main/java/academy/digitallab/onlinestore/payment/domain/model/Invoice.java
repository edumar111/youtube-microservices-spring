package academy.digitallab.onlinestore.payment.domain.model;

import java.math.BigDecimal;
import java.util.List;

/** Lo que este servicio necesita saber de una factura de shopping-service. */
public record Invoice(Long id, String state, List<Item> items) {

    public record Item(BigDecimal quantity, BigDecimal price) {
    }

    public boolean isConfirmed() {
        return "CONFIRMED".equals(state);
    }

    public BigDecimal total() {
        return items.stream()
                .map(item -> item.quantity().multiply(item.price()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
