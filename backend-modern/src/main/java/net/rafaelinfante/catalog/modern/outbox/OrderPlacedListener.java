package net.rafaelinfante.catalog.modern.outbox;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * The consumer end of the seam. Here it just logs; in a real system this is where a notification,
 * a downstream sync, or a message-broker publish would happen.
 */
@Component
public class OrderPlacedListener {

    private static final Logger log = LoggerFactory.getLogger(OrderPlacedListener.class);

    @EventListener
    public void on(OrderPlacedEvent event) {
        log.info("OrderPlaced consumed: order={} payload={}", event.orderId(), event.payload());
    }
}
