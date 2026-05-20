package net.rafaelinfante.catalog.legacy.web.dto;

import net.rafaelinfante.catalog.legacy.domain.Category;

public class CategoryResponse {

    private final Long id;
    private final String name;

    private CategoryResponse(Category category) {
        this.id = category.getId();
        this.name = category.getName();
    }

    public static CategoryResponse from(Category category) {
        return new CategoryResponse(category);
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
