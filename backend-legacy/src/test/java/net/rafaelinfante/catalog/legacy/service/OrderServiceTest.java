package net.rafaelinfante.catalog.legacy.service;

import net.rafaelinfante.catalog.legacy.dao.CustomerDao;
import net.rafaelinfante.catalog.legacy.dao.OrderDao;
import net.rafaelinfante.catalog.legacy.dao.ProductDao;
import net.rafaelinfante.catalog.legacy.domain.Category;
import net.rafaelinfante.catalog.legacy.domain.Customer;
import net.rafaelinfante.catalog.legacy.domain.Order;
import net.rafaelinfante.catalog.legacy.domain.OrderItem;
import net.rafaelinfante.catalog.legacy.domain.OrderStatus;
import net.rafaelinfante.catalog.legacy.domain.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderServiceTest {

    private FakeProductDao productDao;
    private FakeOrderDao orderDao;
    private OrderService orderService;
    private Product widget;

    @BeforeEach
    void setUp() {
        widget = product("WIDGET-1", 2500, 10);
        productDao = new FakeProductDao(widget);
        orderDao = new FakeOrderDao();
        orderService = new OrderService(orderDao, productDao, new FakeCustomerDao());
    }

    @Test
    void placingAnOrderDecrementsStockAndComputesTotal() {
        Order order = orderService.placeOrder(1L, List.of(new OrderLine("WIDGET-1", 3)));

        assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING);
        assertThat(order.getTotalCents()).isEqualTo(7500);
        assertThat(order.getItems()).hasSize(1);
        assertThat(widget.getStockQuantity()).isEqualTo(7);
        assertThat(productDao.updated).contains(widget);
    }

    @Test
    void placingAnOrderBeyondAvailableStockIsRejected() {
        assertThatThrownBy(() -> orderService.placeOrder(1L, List.of(new OrderLine("WIDGET-1", 99))))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Insufficient stock");

        assertThat(widget.getStockQuantity()).isEqualTo(10);
        assertThat(orderDao.saved).isEmpty();
    }

    @Test
    void cancellingAPendingOrderRestocksItsItems() {
        widget.setStockQuantity(7);
        Order order = new Order(new Customer("buyer@example.com", "Buyer"));
        order.addItem(new OrderItem(widget, 3));
        orderDao.put(5L, order);

        Order cancelled = orderService.cancel(5L);

        assertThat(cancelled.getStatus()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(widget.getStockQuantity()).isEqualTo(10);
    }

    @Test
    void shippingAnUnpaidOrderIsRejected() {
        orderDao.put(7L, new Order(new Customer("buyer@example.com", "Buyer")));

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
        product.setCategory(new Category("Test"));
        return product;
    }

    private static final class FakeCustomerDao implements CustomerDao {
        @Override
        public List<Customer> findAll() {
            return Collections.emptyList();
        }

        @Override
        public Customer get(Long id) {
            return id != null && id == 1L ? new Customer("buyer@example.com", "Buyer") : null;
        }
    }

    private static final class FakeProductDao implements ProductDao {
        private final Map<String, Product> bySku = new HashMap<>();
        private final List<Product> updated = new ArrayList<>();

        FakeProductDao(Product... products) {
            for (Product product : products) {
                bySku.put(product.getSku(), product);
            }
        }

        @Override
        public Product findBySku(String sku) {
            return bySku.get(sku);
        }

        @Override
        public void update(Product product) {
            updated.add(product);
        }

        @Override
        public Long save(Product product) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Product get(Long id) {
            throw new UnsupportedOperationException();
        }

        @Override
        public List<Product> findLowStock(int threshold) {
            throw new UnsupportedOperationException();
        }

        @Override
        public List<Product> search(ProductSearchCriteria criteria, int offset, int limit) {
            throw new UnsupportedOperationException();
        }

        @Override
        public long count(ProductSearchCriteria criteria) {
            throw new UnsupportedOperationException();
        }
    }

    private static final class FakeOrderDao implements OrderDao {
        private final Map<Long, Order> store = new HashMap<>();
        private final List<Order> saved = new ArrayList<>();
        private long sequence = 0;

        void put(Long id, Order order) {
            store.put(id, order);
        }

        @Override
        public Long save(Order order) {
            long id = ++sequence;
            store.put(id, order);
            saved.add(order);
            return id;
        }

        @Override
        public Order get(Long id) {
            return store.get(id);
        }

        @Override
        public List<Order> search(OrderStatus status, Long customerId, int offset, int limit) {
            throw new UnsupportedOperationException();
        }

        @Override
        public long count(OrderStatus status, Long customerId) {
            throw new UnsupportedOperationException();
        }
    }
}
