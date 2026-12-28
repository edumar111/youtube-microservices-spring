package academy.digitallab.onlinestore.product.domain.model;

/**
 * Cantidad a descontar del stock de un producto.
 */
public record StockItem(Long productId, Double quantity) {
}
