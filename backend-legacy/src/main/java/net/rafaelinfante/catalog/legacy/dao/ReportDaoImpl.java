package net.rafaelinfante.catalog.legacy.dao;

import net.rafaelinfante.catalog.legacy.domain.OrderStatus;
import net.rafaelinfante.catalog.legacy.service.report.CategoryRevenue;
import net.rafaelinfante.catalog.legacy.service.report.TopProduct;
import org.springframework.orm.hibernate5.support.HibernateDaoSupport;

import java.util.List;

public class ReportDaoImpl extends HibernateDaoSupport implements ReportDao {

    private static final String TOP_PRODUCTS_HQL = """
            select new net.rafaelinfante.catalog.legacy.service.report.TopProduct(
                oi.product.id, oi.sku, oi.productName,
                sum(oi.quantity), sum(oi.unitPriceCents * oi.quantity))
            from OrderItem oi
            where oi.order.status <> :cancelled
            group by oi.product.id, oi.sku, oi.productName
            order by sum(oi.quantity) desc, oi.product.id asc""";

    private static final String REVENUE_BY_CATEGORY_HQL = """
            select new net.rafaelinfante.catalog.legacy.service.report.CategoryRevenue(
                c.id, c.name,
                sum(oi.unitPriceCents * oi.quantity), count(distinct oi.order.id))
            from OrderItem oi
                join oi.product p
                join p.category c
            where oi.order.status <> :cancelled
            group by c.id, c.name
            order by sum(oi.unitPriceCents * oi.quantity) desc, c.id asc""";

    @Override
    public List<TopProduct> topProducts(int limit) {
        return getHibernateTemplate().execute(session ->
                session.createQuery(TOP_PRODUCTS_HQL, TopProduct.class)
                        .setParameter("cancelled", OrderStatus.CANCELLED)
                        .setMaxResults(limit)
                        .list());
    }

    @Override
    public List<CategoryRevenue> revenueByCategory() {
        return getHibernateTemplate().execute(session ->
                session.createQuery(REVENUE_BY_CATEGORY_HQL, CategoryRevenue.class)
                        .setParameter("cancelled", OrderStatus.CANCELLED)
                        .list());
    }
}
