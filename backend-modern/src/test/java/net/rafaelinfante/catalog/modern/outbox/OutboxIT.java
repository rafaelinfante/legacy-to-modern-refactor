package net.rafaelinfante.catalog.modern.outbox;

import net.rafaelinfante.catalog.modern.CatalogApplication;
import net.rafaelinfante.catalog.modern.service.OrderLine;
import net.rafaelinfante.catalog.modern.service.OrderService;
import net.rafaelinfante.catalog.modern.web.dto.OrderResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Proves the order-placement transaction also persists an outbox event, and that the relay
 * publishes it. The poll delay is set high so the scheduler does not fire mid-test — the relay
 * is driven explicitly, keeping the assertions deterministic.
 */
@SpringBootTest(classes = CatalogApplication.class)
@TestPropertySource(properties = "app.outbox.poll-delay-ms=600000")
class OutboxIT {

    @Autowired
    private OrderService orderService;
    @Autowired
    private OutboxEventRepository outbox;
    @Autowired
    private OutboxRelay relay;

    @Test
    void orderPlacementWritesThenPublishesAnOutboxEvent() {
        OrderResponse order = orderService.placeOrder(1L, List.of(new OrderLine("BOOK-CLEAN-ARCH", 1)));

        assertThat(outbox.findByStatusOrderByIdAsc(OutboxStatus.PENDING))
                .anyMatch(e -> e.getAggregateId().equals(order.id()) && e.getEventType().equals("OrderPlaced"));

        relay.publishPending();

        assertThat(outbox.findByAggregateTypeAndAggregateIdOrderByIdAsc("Order", order.id()))
                .singleElement()
                .satisfies(e -> {
                    assertThat(e.getStatus()).isEqualTo(OutboxStatus.PUBLISHED);
                    assertThat(e.getPublishedAt()).isNotNull();
                    assertThat(e.getPayload()).contains("\"orderId\":" + order.id());
                });
    }
}
