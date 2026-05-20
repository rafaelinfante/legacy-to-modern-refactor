package net.rafaelinfante.catalog.legacy.dao;

import net.rafaelinfante.catalog.legacy.domain.Customer;
import org.springframework.orm.hibernate5.support.HibernateDaoSupport;

import java.util.List;

@SuppressWarnings("unchecked")
public class CustomerDaoImpl extends HibernateDaoSupport implements CustomerDao {

    @Override
    public List<Customer> findAll() {
        return (List<Customer>) getHibernateTemplate().find("from Customer c order by c.id asc");
    }

    @Override
    public Customer get(Long id) {
        return getHibernateTemplate().get(Customer.class, id);
    }
}
