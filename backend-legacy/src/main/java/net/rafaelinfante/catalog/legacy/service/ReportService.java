package net.rafaelinfante.catalog.legacy.service;

import net.rafaelinfante.catalog.legacy.dao.ReportDao;
import net.rafaelinfante.catalog.legacy.service.report.CategoryRevenue;
import net.rafaelinfante.catalog.legacy.service.report.TopProduct;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReportService {

    private final ReportDao reportDao;

    public ReportService(ReportDao reportDao) {
        this.reportDao = reportDao;
    }

    @Transactional(readOnly = true)
    public List<TopProduct> topProducts(int limit) {
        return reportDao.topProducts(limit);
    }

    @Transactional(readOnly = true)
    public List<CategoryRevenue> revenueByCategory() {
        return reportDao.revenueByCategory();
    }
}
