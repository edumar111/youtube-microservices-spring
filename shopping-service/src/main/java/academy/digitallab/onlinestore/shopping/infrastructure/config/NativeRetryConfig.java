package academy.digitallab.onlinestore.shopping.infrastructure.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.resilience.annotation.EnableResilientMethods;

/** Activa {@code @Retryable}, el retry nativo de Spring 7. */
@Configuration
@EnableResilientMethods
public class NativeRetryConfig {
}
