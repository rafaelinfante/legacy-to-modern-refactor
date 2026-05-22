package net.rafaelinfante.catalog.modern.outbox;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Component
public class OutboxRelay {

    private static final Logger log = LoggerFactory.getLogger(OutboxRelay.class);

    private final OutboxEventRepository outbox;
    private final ApplicationEventPublisher publisher;

    public OutboxRelay(OutboxEventRepository outbox, ApplicationEventPublisher publisher) {
        this.outbox = outbox;
        this.publisher = publisher;
    }

    /**
     * Polls for unpublished events and dispatches them. If a listener fails the whole batch rolls
     * back and the rows stay PENDING, so delivery is at-least-once.
     */
    @Scheduled(fixedDelayString = "${app.outbox.poll-delay-ms:1000}")
    @Transactional
    public void publishPending() {
        List<OutboxEvent> pending = outbox.findByStatusOrderByIdAsc(OutboxStatus.PENDING);
        if (pending.isEmpty()) {
            return;
        }
        for (OutboxEvent event : pending) {
            publisher.publishEvent(new OrderPlacedEvent(event.getId(), event.getAggregateId(), event.getPayload()));
            event.markPublished(Instant.now());
        }
        log.debug("Published {} outbox event(s)", pending.size());
    }
}
