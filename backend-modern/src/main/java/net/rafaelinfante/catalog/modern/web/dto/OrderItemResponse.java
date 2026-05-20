package net.rafaelinfante.catalog.modern.web.dto;

public record OrderItemResponse(
        Long productId,
        String sku,
        String productName,
        int quantity,
        long unitPriceCents,
        long lineTotalCents) {
}
