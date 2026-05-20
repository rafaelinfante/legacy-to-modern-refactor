package net.rafaelinfante.catalog.legacy.dao;

import net.rafaelinfante.catalog.legacy.domain.Product;
import net.rafaelinfante.catalog.legacy.service.ProductSearchCriteria;

import java.util.List;

public interface ProductDao {

    Long save(Product product);

    void update(Product product);

    Product get(Long id);

    Product findBySku(String sku);

    List<Product> findLowStock(int threshold);

    List<Product> search(ProductSearchCriteria criteria, int offset, int limit);

    long count(ProductSearchCriteria criteria);
}
