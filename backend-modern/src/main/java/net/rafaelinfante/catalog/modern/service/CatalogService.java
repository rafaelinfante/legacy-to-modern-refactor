package net.rafaelinfante.catalog.modern.service;

import net.rafaelinfante.catalog.modern.domain.Category;
import net.rafaelinfante.catalog.modern.domain.Product;
import net.rafaelinfante.catalog.modern.repository.CategoryRepository;
import net.rafaelinfante.catalog.modern.repository.ProductRepository;
import net.rafaelinfante.catalog.modern.repository.ProductSpecifications;
import net.rafaelinfante.catalog.modern.web.dto.CategoryResponse;
import net.rafaelinfante.catalog.modern.web.dto.PageResponse;
import net.rafaelinfante.catalog.modern.web.dto.ProductResponse;
import net.rafaelinfante.catalog.modern.web.mapper.CatalogMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class CatalogService {

    private final ProductRepository products;
    private final CategoryRepository categories;
    private final CatalogMapper mapper;

    public CatalogService(ProductRepository products, CategoryRepository categories, CatalogMapper mapper) {
        this.products = products;
        this.categories = categories;
        this.mapper = mapper;
    }

    @Transactional
    public ProductResponse createProduct(ProductData data) {
        products.findBySku(data.sku()).ifPresent(existing -> {
            throw new BusinessException("A product with SKU " + data.sku() + " already exists");
        });
        Product product = new Product();
        apply(product, data);
        return mapper.toResponse(products.save(product));
    }

    @Transactional
    public ProductResponse updateProduct(Long id, ProductData data) {
        Product product = products.findById(id)
                .orElseThrow(() -> new NotFoundException("Product " + id + " not found"));
        apply(product, data);
        return mapper.toResponse(product);
    }

    @Transactional(readOnly = true)
    public ProductResponse getProduct(Long id) {
        return products.findById(id)
                .map(mapper::toResponse)
                .orElseThrow(() -> new NotFoundException("Product " + id + " not found"));
    }

    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> searchProducts(ProductSearchCriteria criteria, int page, int size) {
        Page<ProductResponse> result = products
                .findAll(toSpecification(criteria), PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id")))
                .map(mapper::toResponse);
        return new PageResponse<>(result.getContent(), result.getNumber(), result.getSize(),
                result.getTotalElements(), result.getTotalPages());
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> lowStock(int threshold) {
        return products.findByStockQuantityLessThanOrderByStockQuantityAsc(threshold).stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> listCategories() {
        return categories.findAllByOrderByNameAsc().stream()
                .map(mapper::toResponse)
                .toList();
    }

    private void apply(Product product, ProductData data) {
        Category category = categories.findById(data.categoryId())
                .orElseThrow(() -> new NotFoundException("Category " + data.categoryId() + " not found"));
        product.setSku(data.sku());
        product.setName(data.name());
        product.setDescription(data.description());
        product.setPriceCents(data.priceCents());
        product.setStockQuantity(data.stockQuantity());
        product.setActive(data.active());
        product.setCategory(category);
    }

    private Specification<Product> toSpecification(ProductSearchCriteria criteria) {
        List<Specification<Product>> filters = new ArrayList<>();
        if (criteria.nameLike() != null && !criteria.nameLike().isBlank()) {
            filters.add(ProductSpecifications.nameContains(criteria.nameLike()));
        }
        if (criteria.categoryId() != null) {
            filters.add(ProductSpecifications.inCategory(criteria.categoryId()));
        }
        if (Boolean.TRUE.equals(criteria.inStock())) {
            filters.add(ProductSpecifications.inStock());
        }
        if (criteria.minPriceCents() != null) {
            filters.add(ProductSpecifications.priceAtLeast(criteria.minPriceCents()));
        }
        if (criteria.maxPriceCents() != null) {
            filters.add(ProductSpecifications.priceAtMost(criteria.maxPriceCents()));
        }
        return Specification.allOf(filters);
    }
}
