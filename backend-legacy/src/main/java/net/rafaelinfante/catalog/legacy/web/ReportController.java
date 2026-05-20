package net.rafaelinfante.catalog.legacy.web;

import net.rafaelinfante.catalog.legacy.service.ReportService;
import net.rafaelinfante.catalog.legacy.service.report.CategoryRevenue;
import net.rafaelinfante.catalog.legacy.service.report.TopProduct;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/top-products")
    public List<TopProduct> topProducts(@RequestParam(defaultValue = "10") int limit) {
        return reportService.topProducts(limit);
    }

    @GetMapping("/revenue-by-category")
    public List<CategoryRevenue> revenueByCategory() {
        return reportService.revenueByCategory();
    }
}
