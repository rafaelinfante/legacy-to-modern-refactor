package net.rafaelinfante.catalog.modern.web;

import net.rafaelinfante.catalog.modern.service.CatalogService;
import net.rafaelinfante.catalog.modern.web.dto.CategoryResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CatalogService catalog;

    public CategoryController(CatalogService catalog) {
        this.catalog = catalog;
    }

    @GetMapping
    public List<CategoryResponse> list() {
        return catalog.listCategories();
    }
}
