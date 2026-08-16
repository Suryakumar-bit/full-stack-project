package com.campus.complaint.config;

import com.campus.complaint.entity.Category;
import com.campus.complaint.entity.Department;
import com.campus.complaint.entity.Role;
import com.campus.complaint.entity.User;
import com.campus.complaint.repository.CategoryRepository;
import com.campus.complaint.repository.DepartmentRepository;
import com.campus.complaint.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Seeds sensible defaults on first startup:
 *  - the bootstrap admin account (when the users table is empty)
 *  - the default departments and complaint categories
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final CategoryRepository categoryRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.bootstrap.admin-email}")
    private String adminEmail;

    @Value("${app.bootstrap.admin-password}")
    private String adminPassword;

    private static final List<String> DEFAULT_DEPARTMENTS =
            List.of("Electrical", "IT", "Hostel", "Transport", "Maintenance", "Library",
                    "Plumbing", "Cleaning");

    private static final List<String> DEFAULT_CATEGORIES =
            List.of("Electrical", "Plumbing", "Internet", "Classroom", "Hostel", "Transport",
                    "Library", "Laboratory", "Cleaning", "Other");

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() == 0) {
            User admin = User.builder()
                    .email(adminEmail)
                    .password(passwordEncoder.encode(adminPassword))
                    .name("System Admin")
                    .role(Role.ADMIN)
                    .active(true)
                    .build();
            userRepository.save(admin);
            log.info("Bootstrapped default admin: {}", adminEmail);
        }

        DEFAULT_DEPARTMENTS.forEach(name -> {
            if (!departmentRepository.existsByNameIgnoreCase(name)) {
                departmentRepository.save(Department.builder().name(name).build());
            }
        });

        DEFAULT_CATEGORIES.forEach(name -> {
            if (!categoryRepository.existsByNameIgnoreCase(name)) {
                categoryRepository.save(Category.builder().name(name).build());
            }
        });

        log.info("Data initialization complete.");
    }
}
