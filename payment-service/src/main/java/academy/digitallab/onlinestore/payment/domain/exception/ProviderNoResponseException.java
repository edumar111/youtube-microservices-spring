package academy.digitallab.onlinestore.payment.domain.exception;

/** No llegó respuesta del proveedor. No dice si el cobro se hizo. */
public class ProviderNoResponseException extends RuntimeException {

    public ProviderNoResponseException(String message, Throwable cause) {
        super(message, cause);
    }
}
