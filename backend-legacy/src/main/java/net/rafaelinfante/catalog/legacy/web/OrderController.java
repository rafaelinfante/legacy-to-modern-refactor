package net.rafaelinfante.catalog.legacy.web;

import net.rafaelinfante.catalog.legacy.domain.Order;
import net.rafaelinfante.catalog.legacy.domain.OrderStatus;
import net.rafaelinfante.catalog.legacy.service.OrderLine;
import net.rafaelinfante.catalog.legacy.service.OrderService;
import net.rafaelinfante.catalog.legacy.service.PageResult;
import net.rafaelinfante.catalog.legacy.web.dto.OrderRequest;
import net.rafaelinfante.catalog.legacy.web.dto.OrderResponse;
import net.rafaelinfante.catalog.legacy.web.dto.PageResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse place(@Valid @RequestBody OrderRequest request) {
        List<OrderLine> lines = request.getLines().stream()
                .map(line -> new OrderLine(line.getSku(), line.getQuantity()))
                .collect(Collectors.toList());
        return OrderResponse.from(orderService.placeOrder(request.getCustomerId(), lines));
    }

    @GetMapping("/{id}")
    public OrderResponse get(@PathVariable Long id) {
        return OrderResponse.from(orderService.getOrder(id));
    }

    @GetMapping
    public PageResponse<OrderResponse> list(@RequestParam(required = false) OrderStatus status,
                                            @RequestParam(required = false) Long customerId,
                                            @RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "20") int size) {
        PageResult<Order> result = orderService.searchOrders(status, customerId, page, size);
        List<OrderResponse> content = result.getContent().stream()
                .map(OrderResponse::from)
                .collect(Collectors.toList());
        return new PageResponse<>(content, result.getPage(), result.getSize(),
                result.getTotalElements(), result.getTotalPages());
    }

    @PostMapping("/{id}/pay")
    public OrderResponse pay(@PathVariable Long id) {
        return OrderResponse.from(orderService.pay(id));
    }

    @PostMapping("/{id}/ship")
    public OrderResponse ship(@PathVariable Long id) {
        return OrderResponse.from(orderService.ship(id));
    }

    @PostMapping("/{id}/cancel")
    public OrderResponse cancel(@PathVariable Long id) {
        return OrderResponse.from(orderService.cancel(id));
    }
}
