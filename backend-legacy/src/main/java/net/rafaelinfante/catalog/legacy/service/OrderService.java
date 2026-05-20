package net.rafaelinfante.catalog.legacy.service;

import net.rafaelinfante.catalog.legacy.dao.CustomerDao;
import net.rafaelinfante.catalog.legacy.dao.OrderDao;
import net.rafaelinfante.catalog.legacy.dao.ProductDao;
import net.rafaelinfante.catalog.legacy.domain.Customer;
import net.rafaelinfante.catalog.legacy.domain.Order;
import net.rafaelinfante.catalog.legacy.domain.OrderItem;
import net.rafaelinfante.catalog.legacy.domain.OrderStatus;
import net.rafaelinfante.catalog.legacy.domain.Product;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OrderService {

    private final OrderDao orderDao;
    private final ProductDao productDao;
    private final CustomerDao customerDao;

    public OrderService(OrderDao orderDao, ProductDao productDao, CustomerDao customerDao) {
        this.orderDao = orderDao;
        this.productDao = productDao;
        this.customerDao = customerDao;
    }

    @Transactional
    public Order placeOrder(Long customerId, List<OrderLine> lines) {
        if (lines == null || lines.isEmpty()) {
            throw new BusinessException("An order must contain at least one line");
        }
        Customer customer = customerDao.get(customerId);
        if (customer == null) {
            throw new NotFoundException("Customer " + customerId + " not found");
        }
        Order order = new Order(customer);
        for (OrderLine line : lines) {
            Product product = productDao.findBySku(line.getSku());
            if (product == null) {
                throw new NotFoundException("Product " + line.getSku() + " not found");
            }
            if (!product.isActive()) {
                throw new BusinessException("Product " + product.getSku() + " is not available for sale");
            }
            if (line.getQuantity() <= 0) {
                throw new BusinessException("Quantity must be positive for " + product.getSku());
            }
            if (product.getStockQuantity() < line.getQuantity()) {
                throw new BusinessException("Insufficient stock for " + product.getSku()
                        + " (requested " + line.getQuantity() + ", available " + product.getStockQuantity() + ")");
            }
            product.setStockQuantity(product.getStockQuantity() - line.getQuantity());
            productDao.update(product);
            order.addItem(new OrderItem(product, line.getQuantity()));
        }
        Long id = orderDao.save(order);
        return orderDao.get(id);
    }

    @Transactional(readOnly = true)
    public Order getOrder(Long id) {
        Order order = orderDao.get(id);
        if (order == null) {
            throw new NotFoundException("Order " + id + " not found");
        }
        return order;
    }

    @Transactional(readOnly = true)
    public PageResult<Order> searchOrders(OrderStatus status, Long customerId, int page, int size) {
        long total = orderDao.count(status, customerId);
        List<Order> content = orderDao.search(status, customerId, page * size, size);
        return new PageResult<>(content, page, size, total);
    }

    @Transactional
    public Order pay(Long id) {
        return transition(id, OrderStatus.PENDING, OrderStatus.PAID);
    }

    @Transactional
    public Order ship(Long id) {
        return transition(id, OrderStatus.PAID, OrderStatus.SHIPPED);
    }

    @Transactional
    public Order cancel(Long id) {
        Order order = getOrder(id);
        if (order.getStatus() == OrderStatus.SHIPPED || order.getStatus() == OrderStatus.CANCELLED) {
            throw new BusinessException("A " + order.getStatus() + " order cannot be cancelled");
        }
        for (OrderItem item : order.getItems()) {
            Product product = item.getProduct();
            product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
            productDao.update(product);
        }
        order.setStatus(OrderStatus.CANCELLED);
        return order;
    }

    private Order transition(Long id, OrderStatus required, OrderStatus next) {
        Order order = getOrder(id);
        if (order.getStatus() != required) {
            throw new BusinessException("Cannot move an order from " + order.getStatus() + " to " + next);
        }
        order.setStatus(next);
        return order;
    }
}
