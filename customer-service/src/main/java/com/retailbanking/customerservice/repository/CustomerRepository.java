package com.retailbanking.customerservice.repository;

import com.retailbanking.customerservice.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    
    Optional<Customer> findBySsnAndActiveTrue(String ssn);

    
    List<Customer> findAllByActiveTrue();

    
    List<Customer> findByFirstNameContainingIgnoreCaseAndActiveTrue(String firstName);

    
    List<Customer> findByLastNameAndActiveTrue(String lastName);

    
    List<Customer> findByCityAndActiveTrue(String city);

    
    List<Customer> findByContactNoAndActiveTrue(String contactNo);

    
    Optional<Customer> findBySsn(String ssn);
}