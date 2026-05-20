package net.rafaelinfante.catalog.legacy.service.report;

public class CategoryRevenue {

    private final Long categoryId;
    private final String categoryName;
    private final long totalRevenueCents;
    private final long orderCount;

    public CategoryRevenue(Long categoryId, String categoryName, Long totalRevenueCents, Long orderCount) {
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.totalRevenueCents = totalRevenueCents == null ? 0L : totalRevenueCents;
        this.orderCount = orderCount == null ? 0L : orderCount;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public long getTotalRevenueCents() {
        return totalRevenueCents;
    }

    public long getOrderCount() {
        return orderCount;
    }
}
