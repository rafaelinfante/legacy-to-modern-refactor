package net.rafaelinfante.catalog.modern.repository;

import net.rafaelinfante.catalog.modern.domain.OrderItem;
import net.rafaelinfante.catalog.modern.domain.OrderStatus;
import net.rafaelinfante.catalog.modern.web.dto.CategoryRevenue;
import net.rafaelinfante.catalog.modern.web.dto.TopProduct;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ReportRepository extends Repository<OrderItem, Long> {

    @Query("""
            select new net.rafaelinfante.catalog.modern.web.dto.TopProduct(
                oi.product.id, oi.sku, oi.productName,
                sum(oi.quantity), sum(oi.unitPriceCents * oi.quantity))
            from OrderItem oi
            where oi.order.status <> :cancelled
            group by oi.product.id, oi.sku, oi.productName
            order by sum(oi.quantity) desc, oi.product.id asc
            """)
    List<TopProduct> topProducts(@Param("cancelled") OrderStatus cancelled, Pageable pageable);

    @Query("""
            select new net.rafaelinfante.catalog.modern.web.dto.CategoryRevenue(
                c.id, c.name,
                sum(oi.unitPriceCents * oi.quantity), count(distinct oi.order.id))
            from OrderItem oi
                join oi.product p
                join p.category c
            where oi.order.status <> :cancelled
            group by c.id, c.name
            order by sum(oi.unitPriceCents * oi.quantity) desc, c.id asc
            """)
    List<CategoryRevenue> revenueByCategory(@Param("cancelled") OrderStatus cancelled);
}
