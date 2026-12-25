package academy.digitallab.onlinestore.payment.infrastructure.adapter.in.scheduler;

import academy.digitallab.onlinestore.payment.domain.port.in.PaymentUseCase;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Resuelve cada pocos segundos los pagos sin respuesta. Sin clave no hay nada que consultar. */
@Component
@ConditionalOnProperty(prefix = "app.idempotency", name = "enabled", havingValue = "true")
public class ReconciliationJob {

    private final PaymentUseCase paymentUseCase;

    public ReconciliationJob(PaymentUseCase paymentUseCase) {
        this.paymentUseCase = paymentUseCase;
    }

    @Scheduled(fixedDelayString = "${app.reconciliation.delay}")
    public void run() {
        paymentUseCase.reconcile();
    }
}
