package net.rafaelinfante.catalog.modern.web.dto;

public record CategoryRevenue(
        Long categoryId,
        String categoryName,
        Long totalRevenueCents,
        Long orderCount) {
}
