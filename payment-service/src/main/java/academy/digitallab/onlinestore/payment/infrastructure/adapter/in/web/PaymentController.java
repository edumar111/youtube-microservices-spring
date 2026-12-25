package academy.digitallab.onlinestore.payment.infrastructure.adapter.in.web;

import academy.digitallab.onlinestore.payment.domain.model.Payment;
import academy.digitallab.onlinestore.payment.domain.model.PaymentStatus;
import academy.digitallab.onlinestore.payment.domain.port.in.PaymentUseCase;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentUseCase paymentUseCase;

    public PaymentController(PaymentUseCase paymentUseCase) {
        this.paymentUseCase = paymentUseCase;
    }

    public record PaymentRequest(@NotNull Long invoiceId) {
    }

    public record PaymentResponse(Long id, Long invoiceId, BigDecimal amount, PaymentStatus status, String chargeId) {
    }

    /** 200 si el cobro está confirmado; 202 si todavía no se sabe y hay que volver a consultar. */
    @PostMapping
    public ResponseEntity<PaymentResponse> pay(@Valid @RequestBody PaymentRequest request) {
        Payment payment = paymentUseCase.pay(request.invoiceId());
        HttpStatus status = payment.status() == PaymentStatus.APPROVED ? HttpStatus.OK : HttpStatus.ACCEPTED;
        return ResponseEntity.status(status).body(toResponse(payment));
    }

    @GetMapping("/{id}")
    public PaymentResponse getById(@PathVariable Long id) {
        return toResponse(paymentUseCase.findById(id));
    }

    private static PaymentResponse toResponse(Payment p) {
        return new PaymentResponse(p.id(), p.invoiceId(), p.amount(), p.status(), p.chargeId());
    }
}
