package net.rafaelinfante.catalog.modern.outbox;

/**
 * In-process stand-in for what a real deployment would put on a broker (Kafka, RabbitMQ, ...).
 * Swapping the listener for a message producer is the only change needed to go distributed.
 */
public record OrderPlacedEvent(long outboxId, long orderId, String payload) {
}
