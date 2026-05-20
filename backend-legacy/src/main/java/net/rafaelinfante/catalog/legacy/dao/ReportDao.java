package net.rafaelinfante.catalog.legacy.dao;

import net.rafaelinfante.catalog.legacy.service.report.CategoryRevenue;
import net.rafaelinfante.catalog.legacy.service.report.TopProduct;

import java.util.List;

public interface ReportDao {

    List<TopProduct> topProducts(int limit);

    List<CategoryRevenue> revenueByCategory();
}
