package academy.digitallab.onlinestore.product;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Primer endpoint del curso: responde un catálogo que vive en memoria. */
@RestController
@RequestMapping("/products")
public class ProductController {

    private static final List<Product> PRODUCTS = List.of(
            new Product(1L, "adidas Cloudfoam Ultimate", 178.89),
            new Product(2L, "under armour Micro G Assert 7", 12.5),
            new Product(3L, "Spring Boot in Action", 40.06));

    @GetMapping
    public List<Product> listAll() {
        return PRODUCTS;
    }
}
