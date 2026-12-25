package academy.digitallab.onlinestore.payment.infrastructure.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.resilience.annotation.EnableResilientMethods;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Activa {@code @Retryable} y la tarea de reconciliación. */
@Configuration
@EnableResilientMethods
@EnableScheduling
public class PaymentConfig {
}
