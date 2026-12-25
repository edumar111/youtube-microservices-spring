package academy.digitallab.onlinestore.payment.domain.port.out;

import academy.digitallab.onlinestore.payment.domain.model.Invoice;

public interface InvoiceClientPort {

    Invoice getInvoice(Long id);
}
