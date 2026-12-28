package academy.digitallab.onlinestore.product.domain.model;

/**
 * Resultado de descontar el stock de una factura. {@code reason} explica el fallo.
 */
public record StockResult(boolean success, String reason) {
}
