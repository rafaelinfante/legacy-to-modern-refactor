package net.rafaelinfante.catalog.legacy.web.dto;

import net.rafaelinfante.catalog.legacy.domain.Customer;

public class CustomerResponse {

    private final Long id;
    private final String email;
    private final String fullName;

    private CustomerResponse(Customer customer) {
        this.id = customer.getId();
        this.email = customer.getEmail();
        this.fullName = customer.getFullName();
    }

    public static CustomerResponse from(Customer customer) {
        return new CustomerResponse(customer);
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getFullName() {
        return fullName;
    }
}
