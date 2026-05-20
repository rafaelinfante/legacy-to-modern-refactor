package net.rafaelinfante.catalog.legacy.web.dto;

import net.rafaelinfante.catalog.legacy.domain.Order;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

public class OrderResponse {

    private final Long id;
    private final Long customerId;
    private final String customerName;
    private final String status;
    private final Instant placedAt;
    private final long totalCents;
    private final List<OrderItemResponse> items;

    private OrderResponse(Order order) {
        this.id = order.getId();
        this.customerId = order.getCustomer().getId();
        this.customerName = order.getCustomer().getFullName();
        this.status = order.getStatus().name();
        this.placedAt = order.getPlacedAt();
        this.totalCents = order.getTotalCents();
        this.items = order.getItems().stream()
                .map(OrderItemResponse::from)
                .collect(Collectors.toList());
    }

    public static OrderResponse from(Order order) {
        return new OrderResponse(order);
    }

    public Long getId() {
        return id;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getStatus() {
        return status;
    }

    public Instant getPlacedAt() {
        return placedAt;
    }

    public long getTotalCents() {
        return totalCents;
    }

    public List<OrderItemResponse> getItems() {
        return items;
    }
}
