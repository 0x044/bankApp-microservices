package com.retailbanking.customerservice.controller;

import com.retailbanking.customerservice.entity.Customer;
import com.retailbanking.customerservice.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/customer")
public class CustomerController {

    @Autowired
    private CustomerRepository customerRepository;

    @PostMapping
    public ResponseEntity<Customer> createCustomer(@RequestBody Customer customer) {
        if (customerRepository.findBySsn(customer.getSsn()).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        customer.setActive(true);
        Customer saved = customerRepository.save(customer);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

        @GetMapping
    public ResponseEntity<List<Customer>> viewAllCustomers() {
        List<Customer> customers = customerRepository.findAllByActiveTrue();
        return ResponseEntity.ok(customers);
    }

        @GetMapping("/ssn/{ssn}")
    public ResponseEntity<Customer> viewCustomerBySsn(@PathVariable String ssn) {
        Optional<Customer> customer = customerRepository.findBySsnAndActiveTrue(ssn);
        return customer.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

        @GetMapping("/check/{ssn}")
    public ResponseEntity<Boolean> checkCustomerBySsn(@PathVariable String ssn) {
        boolean exists = customerRepository.findBySsnAndActiveTrue(ssn).isPresent();
        return ResponseEntity.ok(exists);
    }

        @GetMapping("/firstName/{firstName}")
    public ResponseEntity<List<Customer>> viewCustomersByFirstName(@PathVariable String firstName) {
        List<Customer> customers = customerRepository.findByFirstNameContainingIgnoreCaseAndActiveTrue(firstName);
        return ResponseEntity.ok(customers);
    }

        @GetMapping("/lastName/{lastName}")
    public ResponseEntity<List<Customer>> viewCustomersByLastName(@PathVariable String lastName) {
        List<Customer> customers = customerRepository.findByLastNameAndActiveTrue(lastName);
        return ResponseEntity.ok(customers);
    }

        @GetMapping("/city/{city}")
    public ResponseEntity<List<Customer>> viewCustomersByCity(@PathVariable String city) {
        List<Customer> customers = customerRepository.findByCityAndActiveTrue(city);
        return ResponseEntity.ok(customers);
    }

        @GetMapping("/contact/{contactNo}")
    public ResponseEntity<List<Customer>> viewCustomersByContact(@PathVariable String contactNo) {
        List<Customer> customers = customerRepository.findByContactNoAndActiveTrue(contactNo);
        return ResponseEntity.ok(customers);
    }

        @PostMapping("/update/{ssn}")
    public ResponseEntity<Customer> updateCustomer(@PathVariable String ssn, @RequestBody Customer update) {
        Optional<Customer> optionalCustomer = customerRepository.findBySsn(ssn);
        if (optionalCustomer.isPresent()) {
            Customer customer = optionalCustomer.get();
            customer.setFirstName(update.getFirstName());
            customer.setLastName(update.getLastName());
            customer.setContactNo(update.getContactNo());
            customer.setEmail(update.getEmail());
            customer.setCity(update.getCity());
            // Keep active flag unless specified
            if (update.isActive() != customer.isActive()) {
                customer.setActive(update.isActive());
            }
            Customer saved = customerRepository.save(customer);
            return ResponseEntity.ok(saved);
        }
        return ResponseEntity.notFound().build();
    }

        @GetMapping("/delete/{ssn}")
    public ResponseEntity<String> deleteCustomer(@PathVariable String ssn) {
        Optional<Customer> optionalCustomer = customerRepository.findBySsn(ssn);
        if (optionalCustomer.isPresent()) {
            Customer customer = optionalCustomer.get();
            customer.setActive(false);
            customerRepository.save(customer);
            return ResponseEntity.ok("Customer soft-deleted successfully");
        }
        return ResponseEntity.notFound().build();
    }
}