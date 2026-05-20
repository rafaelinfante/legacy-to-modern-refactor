package net.rafaelinfante.catalog.legacy.dao;

import net.rafaelinfante.catalog.legacy.domain.Order;
import net.rafaelinfante.catalog.legacy.domain.OrderStatus;

import java.util.List;

public interface OrderDao {

    Long save(Order order);

    Order get(Long id);

    List<Order> search(OrderStatus status, Long customerId, int offset, int limit);

    long count(OrderStatus status, Long customerId);
}
