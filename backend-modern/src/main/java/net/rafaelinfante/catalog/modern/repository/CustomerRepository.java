package net.rafaelinfante.catalog.modern.repository;

import net.rafaelinfante.catalog.modern.domain.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    List<Customer> findAllByOrderByIdAsc();
}
