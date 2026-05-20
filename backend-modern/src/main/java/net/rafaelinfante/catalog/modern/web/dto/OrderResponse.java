package net.rafaelinfante.catalog.modern.web.dto;

import java.time.Instant;
import java.util.List;

public record OrderResponse(
        Long id,
        Long customerId,
        String customerName,
        String status,
        Instant placedAt,
        long totalCents,
        List<OrderItemResponse> items) {
}
