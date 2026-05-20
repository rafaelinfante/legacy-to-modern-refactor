package net.rafaelinfante.catalog.legacy.dao;

import net.rafaelinfante.catalog.legacy.domain.Category;
import org.springframework.orm.hibernate5.support.HibernateDaoSupport;

import java.util.List;

@SuppressWarnings("unchecked")
public class CategoryDaoImpl extends HibernateDaoSupport implements CategoryDao {

    @Override
    public List<Category> findAll() {
        return (List<Category>) getHibernateTemplate().find("from Category c order by c.name asc");
    }

    @Override
    public Category get(Long id) {
        return getHibernateTemplate().get(Category.class, id);
    }
}
