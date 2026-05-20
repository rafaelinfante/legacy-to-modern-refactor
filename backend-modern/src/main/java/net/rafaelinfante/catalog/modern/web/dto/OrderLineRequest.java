package net.rafaelinfante.catalog.modern.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record OrderLineRequest(
        @NotBlank String sku,
        @NotNull @Positive Integer quantity) {
}
