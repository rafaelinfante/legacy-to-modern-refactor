package net.rafaelinfante.catalog.modern.web.dto;

public record TopProduct(
        Long productId,
        String sku,
        String name,
        Long totalQuantity,
        Long totalRevenueCents) {
}
