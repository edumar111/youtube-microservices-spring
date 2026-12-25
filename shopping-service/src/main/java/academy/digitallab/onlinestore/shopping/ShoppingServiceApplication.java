package academy.digitallab.onlinestore.shopping;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Shopping Service — facturación. Guarda facturas que apuntan a clientes y productos solo por
 * su identificador: todavía no habla con los otros servicios.
 */
@SpringBootApplication
public class ShoppingServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShoppingServiceApplication.class, args);
    }
}
