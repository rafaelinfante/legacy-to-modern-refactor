package net.rafaelinfante.catalog.legacy.dao;

import net.rafaelinfante.catalog.legacy.domain.Category;

import java.util.List;

public interface CategoryDao {

    List<Category> findAll();

    Category get(Long id);
}
