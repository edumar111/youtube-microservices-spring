package academy.digitallab.onlinestore.payment.domain.port.in;

import academy.digitallab.onlinestore.payment.domain.model.Payment;

public interface PaymentUseCase {

    /** Paga la factura. Repetir la llamada devuelve el mismo pago. */
    Payment pay(Long invoiceId);

    Payment findById(Long id);

    /** Averigua qué pasó con los pagos que se quedaron sin respuesta. */
    void reconcile();
}
