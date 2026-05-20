package net.rafaelinfante.catalog.legacy.dao;

import net.rafaelinfante.catalog.legacy.domain.Order;
import net.rafaelinfante.catalog.legacy.domain.OrderStatus;
import org.hibernate.criterion.DetachedCriteria;
import org.hibernate.criterion.Projections;
import org.hibernate.criterion.Restrictions;
import org.springframework.orm.hibernate5.support.HibernateDaoSupport;

import java.util.List;

@SuppressWarnings("unchecked")
public class OrderDaoImpl extends HibernateDaoSupport implements OrderDao {

    @Override
    public Long save(Order order) {
        return (Long) getHibernateTemplate().save(order);
    }

    @Override
    public Order get(Long id) {
        return getHibernateTemplate().get(Order.class, id);
    }

    @Override
    public List<Order> search(OrderStatus status, Long customerId, int offset, int limit) {
        DetachedCriteria crit = buildCriteria(status, customerId);
        crit.addOrder(org.hibernate.criterion.Order.desc("id"));
        return (List<Order>) getHibernateTemplate().findByCriteria(crit, offset, limit);
    }

    @Override
    public long count(OrderStatus status, Long customerId) {
        DetachedCriteria crit = buildCriteria(status, customerId);
        crit.setProjection(Projections.rowCount());
        List<?> rows = getHibernateTemplate().findByCriteria(crit);
        return ((Number) rows.get(0)).longValue();
    }

    private DetachedCriteria buildCriteria(OrderStatus status, Long customerId) {
        DetachedCriteria crit = DetachedCriteria.forClass(Order.class);
        if (status != null) {
            crit.add(Restrictions.eq("status", status));
        }
        if (customerId != null) {
            crit.createAlias("customer", "cu");
            crit.add(Restrictions.eq("cu.id", customerId));
        }
        return crit;
    }
}
