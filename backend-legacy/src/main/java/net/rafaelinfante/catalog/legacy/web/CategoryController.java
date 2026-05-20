package net.rafaelinfante.catalog.legacy.web;

import net.rafaelinfante.catalog.legacy.service.CatalogService;
import net.rafaelinfante.catalog.legacy.web.dto.CategoryResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CatalogService catalogService;

    public CategoryController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping
    public List<CategoryResponse> list() {
        return catalogService.listCategories().stream()
                .map(CategoryResponse::from)
                .collect(Collectors.toList());
    }
}
