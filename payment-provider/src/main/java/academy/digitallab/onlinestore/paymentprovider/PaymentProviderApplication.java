package academy.digitallab.onlinestore.paymentprovider;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Proveedor de pagos simulado (PAY-017). Hace de sistema externo: guarda los cobros en memoria, no
 * valida nuestros tokens y no se publica en Kong.
 */
@SpringBootApplication
public class PaymentProviderApplication {

    public static void main(String[] args) {
        SpringApplication.run(PaymentProviderApplication.class, args);
    }
}
