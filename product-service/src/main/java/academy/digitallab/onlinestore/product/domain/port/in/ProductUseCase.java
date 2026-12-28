package academy.digitallab.onlinestore.product.domain.port.in;

import academy.digitallab.onlinestore.product.domain.model.Product;
import academy.digitallab.onlinestore.product.domain.model.StockItem;
import academy.digitallab.onlinestore.product.domain.model.StockResult;

import java.util.List;

/**
 * Puerto de entrada: casos de uso del catálogo de productos.
 * Es la API del dominio que consumen los adaptadores de entrada (REST).
 */
public interface ProductUseCase {

    List<Product> findAll();

    Product findById(Long id);

    List<Product> findByCategory(Long categoryId);

    Product create(Product product);

    Product update(Long id, Product product);

    Product delete(Long id);

    Product updateStock(Long id, Double quantity);

    /**
     * Descuenta el stock de todos los ítems o de ninguno. Si el evento ya se procesó, no descuenta
     * nada y devuelve el resultado de la primera vez.
     */
    StockResult discountStock(String eventId, List<StockItem> items);
}
