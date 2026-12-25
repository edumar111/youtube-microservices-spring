package academy.digitallab.onlinestore.payment.infrastructure.adapter.out.client;

import academy.digitallab.onlinestore.payment.domain.exception.NotFoundException;
import academy.digitallab.onlinestore.payment.domain.model.Invoice;
import academy.digitallab.onlinestore.payment.domain.port.out.InvoiceClientPort;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;

@Component
public class InvoiceClientAdapter implements InvoiceClientPort {

    private final InvoiceHttpClient httpClient;

    public InvoiceClientAdapter(InvoiceHttpClient httpClient) {
        this.httpClient = httpClient;
    }

    @Override
    public Invoice getInvoice(Long id) {
        try {
            return httpClient.getInvoice(id);
        } catch (HttpClientErrorException.NotFound e) {
            throw new NotFoundException("Invoice not found: " + id);
        }
    }
}
