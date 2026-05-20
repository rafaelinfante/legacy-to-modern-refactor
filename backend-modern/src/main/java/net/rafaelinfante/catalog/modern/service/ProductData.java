package net.rafaelinfante.catalog.modern.service;

public record ProductData(
        String sku,
        String name,
        String description,
        long priceCents,
        int stockQuantity,
        boolean active,
        Long categoryId) {
}
