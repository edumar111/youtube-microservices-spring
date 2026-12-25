package academy.digitallab.onlinestore.shopping.infrastructure.adapter.in.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

/**
 * DTOs de factura para la API REST.
 */
public final class InvoiceDtos {

    private InvoiceDtos() {
    }

    public record InvoiceItemRequest(
            @NotNull Long productId,
            @NotNull Double quantity,
            @NotNull Double price) {
    }

    public record InvoiceRequest(
            String numberInvoice,
            String description,
            @NotNull Long customerId,
            @NotEmpty @Valid List<InvoiceItemRequest> items) {
    }

    public record InvoiceItemResponse(
            Long id,
            Long productId,
            Double quantity,
            Double price) {
    }

    public record InvoiceResponse(
            Long id,
            String numberInvoice,
            String description,
            Long customerId,
            LocalDate createdAt,
            List<InvoiceItemResponse> items,
            String state) {
    }
}
