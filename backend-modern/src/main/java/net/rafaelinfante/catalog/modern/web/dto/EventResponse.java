package net.rafaelinfante.catalog.modern.web.dto;

import java.time.Instant;

public record EventResponse(
        Long id,
        String aggregateType,
        Long aggregateId,
        String eventType,
        String status,
        String payload,
        Instant createdAt,
        Instant publishedAt) {
}
