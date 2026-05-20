package net.rafaelinfante.catalog.legacy.web.dto;

import net.rafaelinfante.catalog.legacy.domain.OrderItem;

public class OrderItemResponse {

    private final Long productId;
    private final String sku;
    private final String productName;
    private final int quantity;
    private final long unitPriceCents;
    private final long lineTotalCents;

    private OrderItemResponse(OrderItem item) {
        this.productId = item.getProduct().getId();
        this.sku = item.getSku();
        this.productName = item.getProductName();
        this.quantity = item.getQuantity();
        this.unitPriceCents = item.getUnitPriceCents();
        this.lineTotalCents = item.lineTotalCents();
    }

    public static OrderItemResponse from(OrderItem item) {
        return new OrderItemResponse(item);
    }

    public Long getProductId() {
        return productId;
    }

    public String getSku() {
        return sku;
    }

    public String getProductName() {
        return productName;
    }

    public int getQuantity() {
        return quantity;
    }

    public long getUnitPriceCents() {
        return unitPriceCents;
    }

    public long getLineTotalCents() {
        return lineTotalCents;
    }
}
