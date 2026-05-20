package net.rafaelinfante.catalog.modern.service;

import net.rafaelinfante.catalog.modern.domain.Customer;
import net.rafaelinfante.catalog.modern.domain.Order;
import net.rafaelinfante.catalog.modern.domain.OrderItem;
import net.rafaelinfante.catalog.modern.domain.OrderStatus;
import net.rafaelinfante.catalog.modern.domain.Product;
import net.rafaelinfante.catalog.modern.repository.CustomerRepository;
import net.rafaelinfante.catalog.modern.repository.OrderRepository;
import net.rafaelinfante.catalog.modern.outbox.OutboxWriter;
import net.rafaelinfante.catalog.modern.repository.ProductRepository;
import net.rafaelinfante.catalog.modern.web.dto.OrderResponse;
import net.rafaelinfante.catalog.modern.web.mapper.CatalogMapperImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orders;
    @Mock
    private ProductRepository products;
    @Mock
    private CustomerRepository customers;
    @Mock
    private OutboxWriter outboxWriter;

    private OrderService orderService;
    private Product widget;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(orders, products, customers, new CatalogMapperImpl(), outboxWriter);
        widget = product("WIDGET-1", 2500, 10);
    }

    @Test
    void placingAnOrderDecrementsStockAndComputesTotal() {
        when(customers.findById(1L)).thenReturn(Optional.of(new Customer("buyer@example.com", "Buyer")));
        when(products.findBySku("WIDGET-1")).thenReturn(Optional.of(widget));
        when(orders.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        OrderResponse response = orderService.placeOrder(1L, List.of(new OrderLine("WIDGET-1", 3)));

        assertThat(response.status()).isEqualTo("PENDING");
        assertThat(response.totalCents()).isEqualTo(7500);
        assertThat(response.items()).hasSize(1);
        assertThat(widget.getStockQuantity()).isEqualTo(7);
    }

    @Test
    void placingAnOrderBeyondAvailableStockIsRejected() {
        when(customers.findById(1L)).thenReturn(Optional.of(new Customer("buyer@example.com", "Buyer")));
        when(products.findBySku("WIDGET-1")).thenReturn(Optional.of(widget));

        assertThatThrownBy(() -> orderService.placeOrder(1L, List.of(new OrderLine("WIDGET-1", 99))))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Insufficient stock");

        assertThat(widget.getStockQuantity()).isEqualTo(10);
        verify(orders, never()).save(any());
    }

    @Test
    void cancellingAPendingOrderRestocksItsItems() {
        widget.setStockQuantity(7);
        Order order = new Order(new Customer("buyer@example.com", "Buyer"));
        order.addItem(new OrderItem(widget, 3));
        when(orders.findById(5L)).thenReturn(Optional.of(order));

        OrderResponse response = orderService.cancel(5L);

        assertThat(response.status()).isEqualTo("CANCELLED");
        assertThat(widget.getStockQuantity()).isEqualTo(10);
    }

    @Test
    void shippingAnUnpaidOrderIsRejected() {
        when(orders.findById(7L)).thenReturn(Optional.of(new Order(new Customer("buyer@example.com", "Buyer"))));

        assertThatThrownBy(() -> orderService.ship(7L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Cannot move an order from PENDING to SHIPPED");
    }

    private static Product product(String sku, long priceCents, int stock) {
        Product product = new Product();
        product.setSku(sku);
        product.setName(sku);
        product.setPriceCents(priceCents);
        product.setStockQuantity(stock);
        product.setActive(true);
        return product;
    }
}
