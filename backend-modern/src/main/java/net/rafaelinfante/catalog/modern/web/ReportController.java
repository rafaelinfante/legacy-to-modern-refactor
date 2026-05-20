package net.rafaelinfante.catalog.modern.web;

import net.rafaelinfante.catalog.modern.service.ReportService;
import net.rafaelinfante.catalog.modern.web.dto.CategoryRevenue;
import net.rafaelinfante.catalog.modern.web.dto.TopProduct;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reports;

    public ReportController(ReportService reports) {
        this.reports = reports;
    }

    @GetMapping("/top-products")
    public List<TopProduct> topProducts(@RequestParam(defaultValue = "10") int limit) {
        return reports.topProducts(limit);
    }

    @GetMapping("/revenue-by-category")
    public List<CategoryRevenue> revenueByCategory() {
        return reports.revenueByCategory();
    }
}
