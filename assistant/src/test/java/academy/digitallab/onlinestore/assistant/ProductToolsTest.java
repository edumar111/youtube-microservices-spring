package academy.digitallab.onlinestore.assistant;

import academy.digitallab.onlinestore.assistant.ProductTools.ProductInfo;
import academy.digitallab.onlinestore.assistant.ProductTools.ProductSummary;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.LongStream;

import static org.assertj.core.api.Assertions.assertThat;

/** La búsqueda que usa el asistente, con nombres reales del catálogo. */
class ProductToolsTest {

    private final List<ProductInfo> catalog = List.of(
            product(200, "Punk Typewriter Mechanical Gaming Keyboard, 104-Key Wired", 7.37),
            product(175, "Aesthetic And Practical Gaming Keyboard, Layout for Smooth Operation", 5.15),
            product(241, "5-Port USB 3.0 Hub Compatible for /PC/Laptop, Keyboard, Mouse", 3.41),
            product(196, "Wired Keyboard And Mouse Set", 5.5));

    @Test
    void sortsByPriceAndIgnoresProductsThatAreOnlyCompatible() {
        assertThat(ids(ProductTools.search(catalog, "Keyboard", null, false))).containsExactly(175L, 196L, 200L);
        assertThat(ids(ProductTools.search(catalog, "keyboard", null, true))).containsExactly(200L, 196L, 175L);
    }

    @Test
    void filtersByAllTheWordsAndByMaxPrice() {
        assertThat(ids(ProductTools.search(catalog, "gaming keyboard", 6.0, false))).containsExactly(175L);
        assertThat(ids(ProductTools.search(catalog, "printer", null, false))).isEmpty();
    }

    @Test
    void returnsAtMostTenProductsAndTheTotal() {
        List<ProductInfo> many = LongStream.rangeClosed(1, 25).mapToObj(i -> product(i, "Mouse " + i, i)).toList();

        ProductTools.SearchResult result = ProductTools.search(many, null, null, false);

        assertThat(result.total()).isEqualTo(25);
        assertThat(result.products()).hasSize(10);
    }

    private static ProductInfo product(long id, String name, double price) {
        return new ProductInfo(id, name, name, price, 1.0);
    }

    private static List<Long> ids(ProductTools.SearchResult result) {
        return result.products().stream().map(ProductSummary::id).toList();
    }
}
