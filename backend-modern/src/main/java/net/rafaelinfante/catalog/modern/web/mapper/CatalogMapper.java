package net.rafaelinfante.catalog.modern.web.mapper;

import net.rafaelinfante.catalog.modern.domain.Category;
import net.rafaelinfante.catalog.modern.domain.Customer;
import net.rafaelinfante.catalog.modern.domain.Order;
import net.rafaelinfante.catalog.modern.domain.OrderItem;
import net.rafaelinfante.catalog.modern.domain.Product;
import net.rafaelinfante.catalog.modern.outbox.OutboxEvent;
import net.rafaelinfante.catalog.modern.web.dto.CategoryResponse;
import net.rafaelinfante.catalog.modern.web.dto.CustomerResponse;
import net.rafaelinfante.catalog.modern.web.dto.EventResponse;
import net.rafaelinfante.catalog.modern.web.dto.OrderItemResponse;
import net.rafaelinfante.catalog.modern.web.dto.OrderResponse;
import net.rafaelinfante.catalog.modern.web.dto.ProductResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CatalogMapper {

    @Mapping(target = "categoryId", source = "category.id")
    @Mapping(target = "categoryName", source = "category.name")
    ProductResponse toResponse(Product product);

    CategoryResponse toResponse(Category category);

    CustomerResponse toResponse(Customer customer);

    @Mapping(target = "productId", source = "product.id")
    @Mapping(target = "lineTotalCents", expression = "java(item.lineTotalCents())")
    OrderItemResponse toResponse(OrderItem item);

    @Mapping(target = "customerId", source = "customer.id")
    @Mapping(target = "customerName", source = "customer.fullName")
    OrderResponse toResponse(Order order);

    EventResponse toResponse(OutboxEvent event);
}
