package com.storerating.app.config;

import com.storerating.app.entity.Role;
import com.storerating.app.entity.User;
import com.storerating.app.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.name}")
    private String adminName;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.admin.password}")
    private String adminPassword;

    @Value("${app.admin.address}")
    private String adminAddress;

    public DataSeeder(UserRepository userRepository,
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.countByRole(Role.SYSTEM_ADMIN) == 0) {
            User admin = User.builder()
                    .name(adminName)
                    .email(adminEmail)
                    .password(passwordEncoder.encode(adminPassword))
                    .address(adminAddress)
                    .role(Role.SYSTEM_ADMIN)
                    .build();

            userRepository.save(admin);

            System.out.println("==============================================");
            System.out.println("Default System Administrator account created:");
            System.out.println("  Email:    " + adminEmail);
            System.out.println("  Password: " + adminPassword);
            System.out.println("Please change this password after first login.");
            System.out.println("==============================================");
        }
    }
}