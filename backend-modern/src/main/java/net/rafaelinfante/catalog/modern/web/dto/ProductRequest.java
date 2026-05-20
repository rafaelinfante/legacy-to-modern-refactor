package net.rafaelinfante.catalog.modern.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record ProductRequest(
        @NotBlank @Size(max = 64) String sku,
        @NotBlank @Size(max = 255) String name,
        @Size(max = 2000) String description,
        @NotNull @PositiveOrZero Long priceCents,
        @NotNull @PositiveOrZero Integer stockQuantity,
        Boolean active,
        @NotNull Long categoryId) {
}
