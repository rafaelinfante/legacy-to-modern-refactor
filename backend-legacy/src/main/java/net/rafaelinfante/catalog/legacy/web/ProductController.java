package net.rafaelinfante.catalog.legacy.web;

import net.rafaelinfante.catalog.legacy.domain.Product;
import net.rafaelinfante.catalog.legacy.service.CatalogService;
import net.rafaelinfante.catalog.legacy.service.PageResult;
import net.rafaelinfante.catalog.legacy.service.ProductDetails;
import net.rafaelinfante.catalog.legacy.service.ProductSearchCriteria;
import net.rafaelinfante.catalog.legacy.web.dto.PageResponse;
import net.rafaelinfante.catalog.legacy.web.dto.ProductRequest;
import net.rafaelinfante.catalog.legacy.web.dto.ProductResponse;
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

import javax.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final CatalogService catalogService;

    public ProductController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse create(@Valid @RequestBody ProductRequest request) {
        return ProductResponse.from(catalogService.createProduct(toDetails(request)));
    }

    @GetMapping("/{id}")
    public ProductResponse get(@PathVariable Long id) {
        return ProductResponse.from(catalogService.getProduct(id));
    }

    @PutMapping("/{id}")
    public ProductResponse update(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        return ProductResponse.from(catalogService.updateProduct(id, toDetails(request)));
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
        PageResult<Product> result = catalogService.searchProducts(criteria, page, size);
        List<ProductResponse> content = result.getContent().stream()
                .map(ProductResponse::from)
                .collect(Collectors.toList());
        return new PageResponse<>(content, result.getPage(), result.getSize(),
                result.getTotalElements(), result.getTotalPages());
    }

    @GetMapping("/low-stock")
    public List<ProductResponse> lowStock(@RequestParam(defaultValue = "5") int threshold) {
        return catalogService.lowStock(threshold).stream()
                .map(ProductResponse::from)
                .collect(Collectors.toList());
    }

    private ProductDetails toDetails(ProductRequest request) {
        boolean active = request.getActive() == null || request.getActive();
        return new ProductDetails(request.getSku(), request.getName(), request.getDescription(),
                request.getPriceCents(), request.getStockQuantity(), active, request.getCategoryId());
    }
}
