package net.rafaelinfante.catalog.modern.service;

import net.rafaelinfante.catalog.modern.domain.Customer;
import net.rafaelinfante.catalog.modern.domain.Order;
import net.rafaelinfante.catalog.modern.domain.OrderItem;
import net.rafaelinfante.catalog.modern.domain.OrderStatus;
import net.rafaelinfante.catalog.modern.domain.Product;
import net.rafaelinfante.catalog.modern.repository.CustomerRepository;
import net.rafaelinfante.catalog.modern.repository.OrderRepository;
import net.rafaelinfante.catalog.modern.repository.OrderSpecifications;
import net.rafaelinfante.catalog.modern.outbox.OutboxWriter;
import net.rafaelinfante.catalog.modern.repository.ProductRepository;
import net.rafaelinfante.catalog.modern.web.dto.OrderResponse;
import net.rafaelinfante.catalog.modern.web.dto.PageResponse;
import net.rafaelinfante.catalog.modern.web.mapper.CatalogMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orders;
    private final ProductRepository products;
    private final CustomerRepository customers;
    private final CatalogMapper mapper;
    private final OutboxWriter outboxWriter;

    public OrderService(OrderRepository orders, ProductRepository products,
                        CustomerRepository customers, CatalogMapper mapper, OutboxWriter outboxWriter) {
        this.orders = orders;
        this.products = products;
        this.customers = customers;
        this.mapper = mapper;
        this.outboxWriter = outboxWriter;
    }

    @Transactional
    public OrderResponse placeOrder(Long customerId, List<OrderLine> lines) {
        if (lines == null || lines.isEmpty()) {
            throw new BusinessException("An order must contain at least one line");
        }
        Customer customer = customers.findById(customerId)
                .orElseThrow(() -> new NotFoundException("Customer " + customerId + " not found"));
        Order order = new Order(customer);
        for (OrderLine line : lines) {
            Product product = products.findBySku(line.sku())
                    .orElseThrow(() -> new NotFoundException("Product " + line.sku() + " not found"));
            if (!product.isActive()) {
                throw new BusinessException("Product " + product.getSku() + " is not available for sale");
            }
            if (line.quantity() <= 0) {
                throw new BusinessException("Quantity must be positive for " + product.getSku());
            }
            if (product.getStockQuantity() < line.quantity()) {
                throw new BusinessException("Insufficient stock for " + product.getSku()
                        + " (requested " + line.quantity() + ", available " + product.getStockQuantity() + ")");
            }
            product.setStockQuantity(product.getStockQuantity() - line.quantity());
            order.addItem(new OrderItem(product, line.quantity()));
        }
        Order saved = orders.save(order);
        outboxWriter.recordOrderPlaced(saved);
        return mapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(Long id) {
        return mapper.toResponse(load(id));
    }

    @Transactional(readOnly = true)
    public PageResponse<OrderResponse> searchOrders(OrderStatus status, Long customerId, int page, int size) {
        List<Specification<Order>> filters = new ArrayList<>();
        if (status != null) {
            filters.add(OrderSpecifications.hasStatus(status));
        }
        if (customerId != null) {
            filters.add(OrderSpecifications.forCustomer(customerId));
        }
        Page<OrderResponse> result = orders
                .findAll(Specification.allOf(filters), PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id")))
                .map(mapper::toResponse);
        return new PageResponse<>(result.getContent(), result.getNumber(), result.getSize(),
                result.getTotalElements(), result.getTotalPages());
    }

    @Transactional
    public OrderResponse pay(Long id) {
        return transition(id, OrderStatus.PENDING, OrderStatus.PAID);
    }

    @Transactional
    public OrderResponse ship(Long id) {
        return transition(id, OrderStatus.PAID, OrderStatus.SHIPPED);
    }

    @Transactional
    public OrderResponse cancel(Long id) {
        Order order = load(id);
        if (order.getStatus() == OrderStatus.SHIPPED || order.getStatus() == OrderStatus.CANCELLED) {
            throw new BusinessException("A " + order.getStatus() + " order cannot be cancelled");
        }
        for (OrderItem item : order.getItems()) {
            Product product = item.getProduct();
            product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
        }
        order.setStatus(OrderStatus.CANCELLED);
        return mapper.toResponse(order);
    }

    private OrderResponse transition(Long id, OrderStatus required, OrderStatus next) {
        Order order = load(id);
        if (order.getStatus() != required) {
            throw new BusinessException("Cannot move an order from " + order.getStatus() + " to " + next);
        }
        order.setStatus(next);
        return mapper.toResponse(order);
    }

    private Order load(Long id) {
        return orders.findById(id)
                .orElseThrow(() -> new NotFoundException("Order " + id + " not found"));
    }
}
