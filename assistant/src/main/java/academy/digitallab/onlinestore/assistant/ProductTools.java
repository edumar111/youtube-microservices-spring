package academy.digitallab.onlinestore.assistant;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Ep. 15 — herramientas del asistente. El LLM las invoca (function calling) para consultar
 * datos reales del catálogo. Se exponen además como herramientas MCP por el starter mcp-server.
 */
@Component
public class ProductTools {

    private static final int MAX_RESULTS = 10;

    private final RestClient restClient;

    public ProductTools(@Value("${clients.product.url:http://localhost:8091}") String productUrl) {
        this.restClient = RestClient.builder().baseUrl(productUrl).build();
    }

    /** Detalle de producto que el modelo recibe como resultado de la herramienta. */
    public record ProductInfo(Long id, String name, String description, Double price, Double stock) {
    }

    /** Resumen de un producto: solo lo necesario para comparar, porque cada dato gasta tokens. */
    public record ProductSummary(Long id, String name, Double price, Double stock) {
    }

    /** {@code total} cuenta todas las coincidencias, aunque solo se devuelvan las primeras. */
    public record SearchResult(int total, List<ProductSummary> products) {
    }

    @Tool(description = """
            Busca productos del catálogo por tipo y precio, ordenados por precio. Devuelve como mucho 10 y el total
            de coincidencias. Úsala para buscar, comparar o recomendar. Sin texto, busca en todo el catálogo""")
    public SearchResult searchProducts(
            @ToolParam(required = false, description = "Tipo de producto en inglés y singular, porque los nombres "
                    + "del catálogo están en inglés. Ejemplos: keyboard, wireless mouse, router") String text,
            @ToolParam(required = false, description = "Precio máximo en USD") Double maxPrice,
            @ToolParam(required = false, description = "true para ver primero los más caros; por defecto, los más "
                    + "baratos") Boolean mostExpensiveFirst) {
        List<ProductInfo> catalog = restClient.get().uri("/products").retrieve()
                .body(new ParameterizedTypeReference<>() {});
        return search(catalog, text, maxPrice, Boolean.TRUE.equals(mostExpensiveFirst));
    }

    /** Filtrar y ordenar es trabajo de Java: el modelo se equivoca al hacerlo con cientos de productos. */
    static SearchResult search(List<ProductInfo> catalog, String text, Double maxPrice, boolean mostExpensiveFirst) {
        List<String> words = text == null || text.isBlank()
                ? List.of() : List.of(text.toLowerCase(Locale.ROOT).trim().split("\\s+"));
        Comparator<ProductInfo> byPrice = Comparator.comparing(ProductInfo::price);

        List<ProductInfo> matches = catalog.stream()
                .filter(p -> words.stream().allMatch(whatItIs(p.name())::contains))
                .filter(p -> maxPrice == null || p.price() <= maxPrice)
                .sorted(mostExpensiveFirst ? byPrice.reversed() : byPrice)
                .toList();
        return new SearchResult(matches.size(), matches.stream()
                .limit(MAX_RESULTS)
                .map(p -> new ProductSummary(p.id(), p.name(), p.price(), p.stock()))
                .toList());
    }

    /**
     * Los nombres dicen primero qué es el producto y después con qué funciona: "USB Hub Compatible for PC,
     * Keyboard" es un hub, no un teclado. Se busca solo en la primera parte.
     */
    private static String whatItIs(String name) {
        return name.toLowerCase(Locale.ROOT).split("\\b(for|compatible|suitable)\\b", 2)[0];
    }

    @Tool(description = "Obtiene el detalle de un producto por su identificador")
    public ProductInfo getProduct(@ToolParam(description = "Identificador numérico del producto") Long id) {
        return restClient.get().uri("/products/{id}", id).retrieve().body(ProductInfo.class);
    }
}
