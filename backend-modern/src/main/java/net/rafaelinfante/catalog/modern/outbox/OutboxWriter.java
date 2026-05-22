package net.rafaelinfante.catalog.modern.outbox;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import net.rafaelinfante.catalog.modern.domain.Order;
import org.springframework.stereotype.Component;

@Component
public class OutboxWriter {

    private final OutboxEventRepository outbox;
    private final ObjectMapper objectMapper;

    public OutboxWriter(OutboxEventRepository outbox, ObjectMapper objectMapper) {
        this.outbox = outbox;
        this.objectMapper = objectMapper;
    }

    /**
     * Called from inside the order-placement transaction, so the event is committed atomically
     * with the order it describes.
     */
    public void recordOrderPlaced(Order order) {
        OrderPlacedPayload payload = new OrderPlacedPayload(
                order.getId(), order.getCustomer().getId(), order.getTotalCents(), order.getItems().size());
        outbox.save(new OutboxEvent("Order", order.getId(), "OrderPlaced", toJson(payload)));
    }

    private String toJson(OrderPlacedPayload payload) {
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Could not serialize outbox payload", ex);
        }
    }
}
