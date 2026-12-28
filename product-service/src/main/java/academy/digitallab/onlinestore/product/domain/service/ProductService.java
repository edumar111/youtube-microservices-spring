package academy.digitallab.onlinestore.product.domain.service;

import academy.digitallab.onlinestore.product.domain.exception.InsufficientStockException;
import academy.digitallab.onlinestore.product.domain.exception.NotFoundException;
import academy.digitallab.onlinestore.product.domain.model.Product;
import academy.digitallab.onlinestore.product.domain.model.StockItem;
import academy.digitallab.onlinestore.product.domain.model.StockResult;
import academy.digitallab.onlinestore.product.domain.port.in.ProductUseCase;
import academy.digitallab.onlinestore.product.domain.port.out.CategoryRepositoryPort;
import academy.digitallab.onlinestore.product.domain.port.out.ProcessedEventPort;
import academy.digitallab.onlinestore.product.domain.port.out.ProductRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Implementación de los casos de uso de producto. Contiene la lógica de negocio
 * y depende solo de puertos de salida (inyección por constructor).
 */
@Service
public class ProductService implements ProductUseCase {

    private final ProductRepositoryPort productRepository;
    private final CategoryRepositoryPort categoryRepository;
    private final ProcessedEventPort processedEvents;

    public ProductService(ProductRepositoryPort productRepository,
                          CategoryRepositoryPort categoryRepository,
                          ProcessedEventPort processedEvents) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.processedEvents = processedEvents;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> findAll() {
        return productRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Product findById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Product not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> findByCategory(Long categoryId) {
        return productRepository.findByCategoryId(categoryId);
    }

    @Override
    @Transactional
    public Product create(Product product) {
        if (product.category() == null || product.category().id() == null) {
            throw new NotFoundException("Category is required to create a product");
        }
        categoryRepository.findById(product.category().id())
                .orElseThrow(() -> new NotFoundException("Category not found: " + product.category().id()));

        Product toCreate = new Product(
                null,
                product.name(),
                product.description(),
                product.stock(),
                product.price(),
                "CREATED",
                LocalDate.now(),
                product.imageUrl(),
                product.category());
        return productRepository.save(toCreate);
    }

    @Override
    @Transactional
    public Product update(Long id, Product changes) {
        Product current = findById(id);
        Product updated = new Product(
                current.id(),
                changes.name() != null ? changes.name() : current.name(),
                changes.description() != null ? changes.description() : current.description(),
                current.stock(),
                changes.price() != null ? changes.price() : current.price(),
                current.status(),
                current.createdAt(),
                current.imageUrl(),
                current.category());
        return productRepository.save(updated);
    }

    @Override
    @Transactional
    public Product delete(Long id) {
        Product current = findById(id);
        return productRepository.save(current.withStatus("DELETED"));
    }

    @Override
    @Transactional
    public Product updateStock(Long id, Double quantity) {
        return productRepository.save(withDiscount(findById(id), quantity));
    }

    @Override
    @Transactional
    public StockResult discountStock(String eventId, List<StockItem> items) {
        Optional<StockResult> previous = processedEvents.findResult(eventId);
        if (previous.isPresent()) {
            return previous.get();
        }
        StockResult result = discountAll(items);
        // En la misma transacción que el descuento: se guardan los dos o ninguno.
        processedEvents.save(eventId, result);
        return result;
    }

    /** Comprueba todos los ítems antes de guardar ninguno. */
    private StockResult discountAll(List<StockItem> items) {
        Map<Long, Product> discounted = new LinkedHashMap<>();
        try {
            for (StockItem item : items) {
                Product current = discounted.containsKey(item.productId())
                        ? discounted.get(item.productId()) : findById(item.productId());
                discounted.put(item.productId(), withDiscount(current, item.quantity()));
            }
        } catch (InsufficientStockException | NotFoundException ex) {
            return new StockResult(false, ex.getMessage());
        }
        discounted.values().forEach(productRepository::save);
        return new StockResult(true, null);
    }

    private static Product withDiscount(Product product, Double quantity) {
        double newStock = product.stock() - quantity;
        if (newStock < 0) {
            throw new InsufficientStockException("Insufficient stock for product " + product.id()
                    + ": have " + product.stock() + ", requested " + quantity);
        }
        return product.withStock(newStock);
    }
}
