package com.retailbanking.loginservice;

import com.retailbanking.loginservice.entity.User;
import com.retailbanking.loginservice.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@EnableDiscoveryClient
public class LoginServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(LoginServiceApplication.class, args);
    }

    @Bean
    CommandLineRunner initData(UserRepository userRepository) {
        return args -> {
            if (userRepository.findByUsername("admin").isEmpty()) {
                User sampleUser = new User();
                sampleUser.setUsername("admin");
                sampleUser.setPassword("password"); 
                userRepository.save(sampleUser);
            }
        };
    }
}