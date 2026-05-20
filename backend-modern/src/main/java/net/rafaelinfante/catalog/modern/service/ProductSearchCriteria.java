package net.rafaelinfante.catalog.modern.service;

public record ProductSearchCriteria(
        String nameLike,
        Long categoryId,
        Boolean inStock,
        Long minPriceCents,
        Long maxPriceCents) {
}
