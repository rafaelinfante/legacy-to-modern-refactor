package net.rafaelinfante.catalog.legacy.service;

import net.rafaelinfante.catalog.legacy.dao.CustomerDao;
import net.rafaelinfante.catalog.legacy.domain.Customer;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CustomerService {

    private final CustomerDao customerDao;

    public CustomerService(CustomerDao customerDao) {
        this.customerDao = customerDao;
    }

    @Transactional(readOnly = true)
    public List<Customer> listCustomers() {
        return customerDao.findAll();
    }
}
