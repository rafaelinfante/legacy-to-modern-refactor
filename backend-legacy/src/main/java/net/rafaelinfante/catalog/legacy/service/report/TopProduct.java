package net.rafaelinfante.catalog.legacy.service.report;

public class TopProduct {

    private final Long productId;
    private final String sku;
    private final String name;
    private final long totalQuantity;
    private final long totalRevenueCents;

    public TopProduct(Long productId, String sku, String name, Long totalQuantity, Long totalRevenueCents) {
        this.productId = productId;
        this.sku = sku;
        this.name = name;
        this.totalQuantity = totalQuantity == null ? 0L : totalQuantity;
        this.totalRevenueCents = totalRevenueCents == null ? 0L : totalRevenueCents;
    }

    public Long getProductId() {
        return productId;
    }

    public String getSku() {
        return sku;
    }

    public String getName() {
        return name;
    }

    public long getTotalQuantity() {
        return totalQuantity;
    }

    public long getTotalRevenueCents() {
        return totalRevenueCents;
    }
}
