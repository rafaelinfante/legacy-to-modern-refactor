package net.rafaelinfante.catalog.legacy.service;

import net.rafaelinfante.catalog.legacy.dao.CategoryDao;
import net.rafaelinfante.catalog.legacy.dao.ProductDao;
import net.rafaelinfante.catalog.legacy.domain.Category;
import net.rafaelinfante.catalog.legacy.domain.Product;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CatalogService {

    private final ProductDao productDao;
    private final CategoryDao categoryDao;

    public CatalogService(ProductDao productDao, CategoryDao categoryDao) {
        this.productDao = productDao;
        this.categoryDao = categoryDao;
    }

    @Transactional
    public Product createProduct(ProductDetails details) {
        if (productDao.findBySku(details.getSku()) != null) {
            throw new BusinessException("A product with SKU " + details.getSku() + " already exists");
        }
        Product product = new Product();
        apply(product, details);
        Long id = productDao.save(product);
        return productDao.get(id);
    }

    @Transactional
    public Product updateProduct(Long id, ProductDetails details) {
        Product product = getProduct(id);
        apply(product, details);
        productDao.update(product);
        return product;
    }

    @Transactional(readOnly = true)
    public Product getProduct(Long id) {
        Product product = productDao.get(id);
        if (product == null) {
            throw new NotFoundException("Product " + id + " not found");
        }
        return product;
    }

    @Transactional(readOnly = true)
    public PageResult<Product> searchProducts(ProductSearchCriteria criteria, int page, int size) {
        long total = productDao.count(criteria);
        List<Product> content = productDao.search(criteria, page * size, size);
        return new PageResult<>(content, page, size, total);
    }

    @Transactional(readOnly = true)
    public List<Product> lowStock(int threshold) {
        return productDao.findLowStock(threshold);
    }

    @Transactional(readOnly = true)
    public List<Category> listCategories() {
        return categoryDao.findAll();
    }

    private void apply(Product product, ProductDetails details) {
        Category category = categoryDao.get(details.getCategoryId());
        if (category == null) {
            throw new NotFoundException("Category " + details.getCategoryId() + " not found");
        }
        product.setSku(details.getSku());
        product.setName(details.getName());
        product.setDescription(details.getDescription());
        product.setPriceCents(details.getPriceCents());
        product.setStockQuantity(details.getStockQuantity());
        product.setActive(details.isActive());
        product.setCategory(category);
    }
}
