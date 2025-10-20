package com.retailbanking.customerservice;

import com.retailbanking.customerservice.entity.Customer;
import com.retailbanking.customerservice.repository.CustomerRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.Bean;

import java.util.Arrays;

@SpringBootApplication
@EnableDiscoveryClient
public class CustomerServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CustomerServiceApplication.class, args);
    }

    @Bean
    CommandLineRunner initData(CustomerRepository customerRepository) {
        return args -> {
            
            if (customerRepository.findBySsnAndActiveTrue("123-45-6789").isEmpty()) {
                Customer c1 = new Customer();
                c1.setSsn("123-45-6789");
                c1.setFirstName("John");
                c1.setLastName("Doe");
                c1.setContactNo("555-0101");
                c1.setEmail("john.doe@email.com");
                c1.setCity("New York");
                c1.setActive(true);

                Customer c2 = new Customer();
                c2.setSsn("987-65-4321");
                c2.setFirstName("Jane");
                c2.setLastName("Smith");
                c2.setContactNo("555-0202");
                c2.setEmail("jane.smith@email.com");
                c2.setCity("Los Angeles");
                c2.setActive(true);

                customerRepository.saveAll(Arrays.asList(c1, c2));
            }
        };
    }
}