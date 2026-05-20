package net.rafaelinfante.catalog.legacy.web.dto;

import net.rafaelinfante.catalog.legacy.domain.Product;

import java.time.Instant;

public class ProductResponse {

    private final Long id;
    private final String sku;
    private final String name;
    private final String description;
    private final long priceCents;
    private final int stockQuantity;
    private final boolean active;
    private final Long categoryId;
    private final String categoryName;
    private final Instant createdAt;

    private ProductResponse(Product product) {
        this.id = product.getId();
        this.sku = product.getSku();
        this.name = product.getName();
        this.description = product.getDescription();
        this.priceCents = product.getPriceCents();
        this.stockQuantity = product.getStockQuantity();
        this.active = product.isActive();
        this.categoryId = product.getCategory().getId();
        this.categoryName = product.getCategory().getName();
        this.createdAt = product.getCreatedAt();
    }

    public static ProductResponse from(Product product) {
        return new ProductResponse(product);
    }

    public Long getId() {
        return id;
    }

    public String getSku() {
        return sku;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public long getPriceCents() {
        return priceCents;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public boolean isActive() {
        return active;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
