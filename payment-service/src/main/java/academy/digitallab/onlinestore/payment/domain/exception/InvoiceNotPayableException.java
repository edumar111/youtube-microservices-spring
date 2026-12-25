package academy.digitallab.onlinestore.payment.domain.exception;

/** Solo se pagan facturas confirmadas por la saga. */
public class InvoiceNotPayableException extends RuntimeException {

    public InvoiceNotPayableException(String message) {
        super(message);
    }
}
