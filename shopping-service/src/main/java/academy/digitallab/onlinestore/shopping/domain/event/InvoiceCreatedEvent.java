package academy.digitallab.onlinestore.shopping.domain.event;

import java.util.List;

/**
 * Evento de dominio publicado cuando se crea una factura (ep. 12). Dispara la saga que
 * descuenta stock en product-service.
 *
 * <p>{@code eventId} identifica el evento: si Kafka lo entrega dos veces, product-service lo reconoce.
 * El id de la factura no sirve para eso, porque la semilla reinicia la secuencia en cada arranque.
 */
public record InvoiceCreatedEvent(String eventId, Long invoiceId, Long customerId, List<Item> items) {

    public record Item(Long productId, Double quantity) {
    }
}
