package net.rafaelinfante.catalog.modern.web.dto;

import java.time.Instant;

public record ProductResponse(
        Long id,
        String sku,
        String name,
        String description,
        long priceCents,
        int stockQuantity,
        boolean active,
        Long categoryId,
        String categoryName,
        Instant createdAt) {
}
