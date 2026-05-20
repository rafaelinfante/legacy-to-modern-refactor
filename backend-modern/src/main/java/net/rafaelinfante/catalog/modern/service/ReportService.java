package net.rafaelinfante.catalog.modern.service;

import net.rafaelinfante.catalog.modern.domain.OrderStatus;
import net.rafaelinfante.catalog.modern.repository.ReportRepository;
import net.rafaelinfante.catalog.modern.web.dto.CategoryRevenue;
import net.rafaelinfante.catalog.modern.web.dto.TopProduct;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReportService {

    private final ReportRepository reports;

    public ReportService(ReportRepository reports) {
        this.reports = reports;
    }

    @Transactional(readOnly = true)
    public List<TopProduct> topProducts(int limit) {
        return reports.topProducts(OrderStatus.CANCELLED, PageRequest.of(0, limit));
    }

    @Transactional(readOnly = true)
    public List<CategoryRevenue> revenueByCategory() {
        return reports.revenueByCategory(OrderStatus.CANCELLED);
    }
}
