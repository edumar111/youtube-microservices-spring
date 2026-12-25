package academy.digitallab.onlinestore.paymentprovider;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
public class ChargeController {

    private final ChargeLedger ledger;
    private final LostResponses lostResponses;

    public ChargeController(ChargeLedger ledger, LostResponses lostResponses) {
        this.ledger = ledger;
        this.lostResponses = lostResponses;
    }

    public record ChargeRequest(@NotBlank String reference, @NotNull @Positive BigDecimal amount) {
    }

    @PostMapping("/charges")
    public Charge charge(@RequestHeader(name = "Idempotency-Key", required = false) String key,
                         @Valid @RequestBody ChargeRequest request) {
        Charge charge = ledger.charge(request.reference(), request.amount(), key);
        lostResponses.maybeLose(charge);   // primero cobra y después pierde la respuesta
        return charge;
    }

    @GetMapping("/charges/by-key/{key}")
    public ResponseEntity<Charge> byKey(@PathVariable String key) {
        return ResponseEntity.of(ledger.findByKey(key));
    }

    /** Lo que vería el cliente en su extracto. */
    @GetMapping("/charges")
    public List<Charge> byReference(@RequestParam String reference) {
        return ledger.findByReference(reference);
    }

    /** Solo para la demo: pierde la respuesta de los próximos {@code times} cobros. */
    @PostMapping("/simulator/lose-responses")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void loseResponses(@RequestParam int times) {
        lostResponses.loseNext(times);
    }

    @ExceptionHandler(ChargeLedger.KeyReusedException.class)
    public ProblemDetail handleKeyReused(ChargeLedger.KeyReusedException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_CONTENT, ex.getMessage());
    }
}
