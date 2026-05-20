package net.rafaelinfante.catalog.legacy.service;

public class ProductDetails {

    private final String sku;
    private final String name;
    private final String description;
    private final long priceCents;
    private final int stockQuantity;
    private final boolean active;
    private final Long categoryId;

    public ProductDetails(String sku, String name, String description, long priceCents,
                          int stockQuantity, boolean active, Long categoryId) {
        this.sku = sku;
        this.name = name;
        this.description = description;
        this.priceCents = priceCents;
        this.stockQuantity = stockQuantity;
        this.active = active;
        this.categoryId = categoryId;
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
}
