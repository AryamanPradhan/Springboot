package com.ecommerce.ecom.config;

import com.ecommerce.ecom.entity.Role;
import com.ecommerce.ecom.entity.User;
import com.ecommerce.ecom.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        String adminEmail = "admin@ecom.com";

        if (!userRepository.existsByEmail(adminEmail)) {
            User admin = new User("Super Admin", adminEmail, passwordEncoder.encode("admin123"));
            admin.setRole(Role.ADMIN);
            userRepository.save(admin);
            System.out.println("Default ADMIN created: " + adminEmail + " / admin123");
        }
    }
}