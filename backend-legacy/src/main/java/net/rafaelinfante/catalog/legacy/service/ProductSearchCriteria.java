package net.rafaelinfante.catalog.legacy.service;

public class ProductSearchCriteria {

    private final String nameLike;
    private final Long categoryId;
    private final Boolean inStock;
    private final Long minPriceCents;
    private final Long maxPriceCents;

    public ProductSearchCriteria(String nameLike, Long categoryId, Boolean inStock,
                                 Long minPriceCents, Long maxPriceCents) {
        this.nameLike = nameLike;
        this.categoryId = categoryId;
        this.inStock = inStock;
        this.minPriceCents = minPriceCents;
        this.maxPriceCents = maxPriceCents;
    }

    public String getNameLike() {
        return nameLike;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public Boolean getInStock() {
        return inStock;
    }

    public Long getMinPriceCents() {
        return minPriceCents;
    }

    public Long getMaxPriceCents() {
        return maxPriceCents;
    }
}
