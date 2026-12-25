package academy.digitallab.onlinestore.shopping.domain.model;

/**
 * Ítem de factura. Del producto solo guarda {@code productId}: sus datos viven en product-service.
 */
public record InvoiceItem(
        Long id,
        Double quantity,
        Double price,
        Long productId
) {
}
