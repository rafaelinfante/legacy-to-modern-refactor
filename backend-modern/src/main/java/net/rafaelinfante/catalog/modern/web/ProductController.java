package net.rafaelinfante.catalog.modern.web;

import jakarta.validation.Valid;
import net.rafaelinfante.catalog.modern.service.CatalogService;
import net.rafaelinfante.catalog.modern.service.ProductData;
import net.rafaelinfante.catalog.modern.service.ProductSearchCriteria;
import net.rafaelinfante.catalog.modern.web.dto.PageResponse;
import net.rafaelinfante.catalog.modern.web.dto.ProductRequest;
import net.rafaelinfante.catalog.modern.web.dto.ProductResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final CatalogService catalog;

    public ProductController(CatalogService catalog) {
        this.catalog = catalog;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse create(@Valid @RequestBody ProductRequest request) {
        return catalog.createProduct(toData(request));
    }

    @GetMapping("/{id}")
    public ProductResponse get(@PathVariable Long id) {
        return catalog.getProduct(id);
    }

    @PutMapping("/{id}")
    public ProductResponse update(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        return catalog.updateProduct(id, toData(request));
    }

    @GetMapping
    public PageResponse<ProductResponse> list(@RequestParam(required = false) String q,
                                              @RequestParam(required = false) Long categoryId,
                                              @RequestParam(required = false) Boolean inStock,
                                              @RequestParam(required = false) Long minPrice,
                                              @RequestParam(required = false) Long maxPrice,
                                              @RequestParam(defaultValue = "0") int page,
                                              @RequestParam(defaultValue = "20") int size) {
        ProductSearchCriteria criteria = new ProductSearchCriteria(q, categoryId, inStock, minPrice, maxPrice);
        return catalog.searchProducts(criteria, page, size);
    }

    @GetMapping("/low-stock")
    public List<ProductResponse> lowStock(@RequestParam(defaultValue = "5") int threshold) {
        return catalog.lowStock(threshold);
    }

    private ProductData toData(ProductRequest request) {
        boolean active = request.active() == null || request.active();
        return new ProductData(request.sku(), request.name(), request.description(),
                request.priceCents(), request.stockQuantity(), active, request.categoryId());
    }
}
