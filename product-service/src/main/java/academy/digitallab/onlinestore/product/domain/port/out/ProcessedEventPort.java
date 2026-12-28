package academy.digitallab.onlinestore.product.domain.port.out;

import academy.digitallab.onlinestore.product.domain.model.StockResult;

import java.util.Optional;

/**
 * Puerto de salida: eventos ya procesados, con su resultado. Permite reconocer un evento repetido.
 */
public interface ProcessedEventPort {

    Optional<StockResult> findResult(String eventId);

    void save(String eventId, StockResult result);
}
