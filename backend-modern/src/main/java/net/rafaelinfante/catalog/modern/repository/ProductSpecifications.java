package net.rafaelinfante.catalog.modern.repository;

import net.rafaelinfante.catalog.modern.domain.Product;
import org.springframework.data.jpa.domain.Specification;

public final class ProductSpecifications {

    private ProductSpecifications() {
    }

    public static Specification<Product> nameContains(String text) {
        String pattern = "%" + text.toLowerCase() + "%";
        return (root, query, cb) -> cb.like(cb.lower(root.get("name")), pattern);
    }

    public static Specification<Product> inCategory(Long categoryId) {
        return (root, query, cb) -> cb.equal(root.get("category").get("id"), categoryId);
    }

    public static Specification<Product> inStock() {
        return (root, query, cb) -> cb.greaterThan(root.get("stockQuantity"), 0);
    }

    public static Specification<Product> priceAtLeast(long minCents) {
        return (root, query, cb) -> cb.ge(root.get("priceCents"), minCents);
    }

    public static Specification<Product> priceAtMost(long maxCents) {
        return (root, query, cb) -> cb.le(root.get("priceCents"), maxCents);
    }
}
