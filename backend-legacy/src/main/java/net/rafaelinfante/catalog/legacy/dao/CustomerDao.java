package net.rafaelinfante.catalog.legacy.dao;

import net.rafaelinfante.catalog.legacy.domain.Customer;

import java.util.List;

public interface CustomerDao {

    List<Customer> findAll();

    Customer get(Long id);
}
