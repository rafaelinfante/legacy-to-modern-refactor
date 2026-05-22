package net.rafaelinfante.catalog.modern.outbox;

public record OrderPlacedPayload(Long orderId, Long customerId, long totalCents, int itemCount) {
}
