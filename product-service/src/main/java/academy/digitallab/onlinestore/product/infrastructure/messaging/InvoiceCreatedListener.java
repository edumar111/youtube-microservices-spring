package academy.digitallab.onlinestore.product.infrastructure.messaging;

import academy.digitallab.onlinestore.product.domain.model.StockItem;
import academy.digitallab.onlinestore.product.domain.model.StockResult;
import academy.digitallab.onlinestore.product.domain.port.in.ProductUseCase;
import academy.digitallab.onlinestore.product.infrastructure.messaging.SagaEvents.InvoiceCreatedEvent;
import academy.digitallab.onlinestore.product.infrastructure.messaging.SagaEvents.StockProcessedEvent;
import tools.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Ep. 12 — participante de la saga en product-service: al recibir InvoiceCreated descuenta
 * el stock de todos los ítems, o de ninguno si alguno falla, y publica el resultado
 * (StockProcessed) para que shopping confirme o compense la factura.
 *
 * <p>Kafka puede entregar un evento más de una vez. Si se repite, no se descuenta de nuevo, pero sí se
 * vuelve a publicar el mismo resultado, por si el primer envío no llegó a salir.
 */
@Component
@ConditionalOnProperty(prefix = "app.saga", name = "enabled", havingValue = "true")
public class InvoiceCreatedListener {

    private static final Logger log = LoggerFactory.getLogger(InvoiceCreatedListener.class);

    private final ProductUseCase productUseCase;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final String stockProcessedTopic;

    public InvoiceCreatedListener(ProductUseCase productUseCase,
                                  KafkaTemplate<String, String> kafkaTemplate,
                                  ObjectMapper objectMapper,
                                  @Value("${app.saga.topics.stock-processed}") String stockProcessedTopic) {
        this.productUseCase = productUseCase;
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.stockProcessedTopic = stockProcessedTopic;
    }

    @KafkaListener(topics = "${app.saga.topics.invoice-created}", groupId = "product-saga")
    public void onInvoiceCreated(String message) {
        InvoiceCreatedEvent event = objectMapper.readValue(message, InvoiceCreatedEvent.class);
        StockProcessedEvent result;
        try {
            StockResult stock = productUseCase.discountStock(event.eventId(), event.items().stream()
                    .map(item -> new StockItem(item.productId(), item.quantity()))
                    .toList());
            result = new StockProcessedEvent(event.invoiceId(), stock.success(), stock.reason());
            log.info("Saga: factura {}, stock descontado: {}", event.invoiceId(), stock.success());
        } catch (DataIntegrityViolationException ex) {
            // Otra instancia registró el mismo evento a la vez: Kafka reintenta y se lee su resultado.
            throw ex;
        } catch (Exception ex) {
            result = new StockProcessedEvent(event.invoiceId(), false, ex.getMessage());
            log.warn("Saga: fallo al descontar stock para factura {}: {}", event.invoiceId(), ex.toString());
        }
        kafkaTemplate.send(stockProcessedTopic, String.valueOf(event.invoiceId()),
                objectMapper.writeValueAsString(result));
    }
}
