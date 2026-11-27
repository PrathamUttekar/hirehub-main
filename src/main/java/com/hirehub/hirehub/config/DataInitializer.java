package com.hirehub.hirehub.config;

import com.hirehub.hirehub.entity.JobCategory;
import com.hirehub.hirehub.entity.Role;
import com.hirehub.hirehub.entity.User;
import com.hirehub.hirehub.repository.JobCategoryRepository;
import com.hirehub.hirehub.repository.RoleRepository;
import com.hirehub.hirehub.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

/**
 * DataInitializer runs on application startup.
 * Automatically seeds default roles, categories, and an initial admin account
 * so the application works out-of-the-box on a fresh database.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private JobCategoryRepository jobCategoryRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedRoles();
        seedJobCategories();
        seedDefaultAdmin();
    }

    private void seedRoles() {
        List<String> defaultRoles = List.of("USER", "RECRUITER", "ADMIN");
        for (String roleName : defaultRoles) {
            if (roleRepository.findByRoleName(roleName).isEmpty()) {
                Role role = new Role();
                role.setRoleName(roleName);
                roleRepository.save(role);
            }
        }
    }

    private void seedJobCategories() {
        List<String> defaultCategories = List.of(
                "Technology",
                "Finance",
                "Marketing",
                "Design",
                "Sales",
                "Human Resources"
        );
        for (String catName : defaultCategories) {
            if (jobCategoryRepository.findByName(catName).isEmpty()) {
                JobCategory category = new JobCategory();
                category.setName(catName);
                jobCategoryRepository.save(category);
            }
        }
    }

    private void seedDefaultAdmin() {
        String adminEmail = "admin@hirehub.com";
        if (userRepository.findByEmail(adminEmail).isEmpty()) {
            Role adminRole = roleRepository.findByRoleName("ADMIN").orElse(null);
            if (adminRole != null) {
                User admin = new User();
                admin.setName("HireHub Administrator");
                admin.setEmail(adminEmail);
                admin.setPassword(passwordEncoder.encode("Admin@123"));
                admin.setPhone("0000000000");
                admin.setActive(true);
                admin.setHeadline("Platform Administrator");
                admin.setRoles(Set.of(adminRole));
                userRepository.save(admin);
            }
        }
    }
}
