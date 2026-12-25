package academy.digitallab.onlinestore.payment.domain.port.out;

import academy.digitallab.onlinestore.payment.domain.model.Payment;

import java.util.Optional;

/** Las dos operaciones lanzan {@code ProviderNoResponseException} si el proveedor no contesta. */
public interface PaymentProviderPort {

    /** Cobra y devuelve el identificador del cobro. */
    String charge(Payment payment);

    /** Busca el cobro hecho con la clave del pago. */
    Optional<String> findCharge(Payment payment);
}
