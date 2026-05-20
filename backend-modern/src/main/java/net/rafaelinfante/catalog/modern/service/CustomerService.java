package net.rafaelinfante.catalog.modern.service;

import net.rafaelinfante.catalog.modern.repository.CustomerRepository;
import net.rafaelinfante.catalog.modern.web.dto.CustomerResponse;
import net.rafaelinfante.catalog.modern.web.mapper.CatalogMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CustomerService {

    private final CustomerRepository customers;
    private final CatalogMapper mapper;

    public CustomerService(CustomerRepository customers, CatalogMapper mapper) {
        this.customers = customers;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> listCustomers() {
        return customers.findAllByOrderByIdAsc().stream()
                .map(mapper::toResponse)
                .toList();
    }
}
