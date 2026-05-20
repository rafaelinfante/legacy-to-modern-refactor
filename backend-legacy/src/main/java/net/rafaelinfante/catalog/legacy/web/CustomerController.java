package net.rafaelinfante.catalog.legacy.web;

import net.rafaelinfante.catalog.legacy.service.CustomerService;
import net.rafaelinfante.catalog.legacy.web.dto.CustomerResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping
    public List<CustomerResponse> list() {
        return customerService.listCustomers().stream()
                .map(CustomerResponse::from)
                .collect(Collectors.toList());
    }
}
