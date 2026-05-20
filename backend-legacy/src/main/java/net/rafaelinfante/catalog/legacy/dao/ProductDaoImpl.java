package net.rafaelinfante.catalog.legacy.dao;

import net.rafaelinfante.catalog.legacy.domain.Product;
import net.rafaelinfante.catalog.legacy.service.ProductSearchCriteria;
import org.hibernate.criterion.DetachedCriteria;
import org.hibernate.criterion.MatchMode;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Projections;
import org.hibernate.criterion.Restrictions;
import org.springframework.orm.hibernate5.support.HibernateDaoSupport;

import java.util.List;

@SuppressWarnings("unchecked")
public class ProductDaoImpl extends HibernateDaoSupport implements ProductDao {

    @Override
    public Long save(Product product) {
        return (Long) getHibernateTemplate().save(product);
    }

    @Override
    public void update(Product product) {
        getHibernateTemplate().update(product);
    }

    @Override
    public Product get(Long id) {
        return getHibernateTemplate().get(Product.class, id);
    }

    @Override
    public Product findBySku(String sku) {
        List<Product> matches = (List<Product>) getHibernateTemplate()
                .find("from Product p where p.sku = ?0", sku);
        return matches.isEmpty() ? null : matches.get(0);
    }

    @Override
    public List<Product> findLowStock(int threshold) {
        return (List<Product>) getHibernateTemplate()
                .find("from Product p where p.stockQuantity < ?0 order by p.stockQuantity asc", threshold);
    }

    @Override
    public List<Product> search(ProductSearchCriteria criteria, int offset, int limit) {
        DetachedCriteria crit = buildCriteria(criteria);
        crit.addOrder(Order.asc("id"));
        return (List<Product>) getHibernateTemplate().findByCriteria(crit, offset, limit);
    }

    @Override
    public long count(ProductSearchCriteria criteria) {
        DetachedCriteria crit = buildCriteria(criteria);
        crit.setProjection(Projections.rowCount());
        List<?> rows = getHibernateTemplate().findByCriteria(crit);
        return ((Number) rows.get(0)).longValue();
    }

    private DetachedCriteria buildCriteria(ProductSearchCriteria criteria) {
        DetachedCriteria crit = DetachedCriteria.forClass(Product.class);
        if (criteria.getNameLike() != null && !criteria.getNameLike().isBlank()) {
            crit.add(Restrictions.ilike("name", criteria.getNameLike(), MatchMode.ANYWHERE));
        }
        if (criteria.getCategoryId() != null) {
            crit.createAlias("category", "c");
            crit.add(Restrictions.eq("c.id", criteria.getCategoryId()));
        }
        if (Boolean.TRUE.equals(criteria.getInStock())) {
            crit.add(Restrictions.gt("stockQuantity", 0));
        }
        if (criteria.getMinPriceCents() != null) {
            crit.add(Restrictions.ge("priceCents", criteria.getMinPriceCents()));
        }
        if (criteria.getMaxPriceCents() != null) {
            crit.add(Restrictions.le("priceCents", criteria.getMaxPriceCents()));
        }
        return crit;
    }
}
