package academy.digitallab.onlinestore.payment.domain.model;

public enum PaymentStatus {
    /** Guardado, todavía sin resultado del proveedor. */
    PENDING,
    /** El proveedor confirmó el cobro. */
    APPROVED,
    /** El proveedor no respondió: puede que haya cobrado y puede que no. No es un fallo. */
    UNKNOWN
}
