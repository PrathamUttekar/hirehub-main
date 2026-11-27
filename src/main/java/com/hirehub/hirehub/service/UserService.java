package com.hirehub.hirehub.service;

import com.hirehub.hirehub.dto.RegisterRequest;
import com.hirehub.hirehub.entity.Role;
import com.hirehub.hirehub.entity.User;
import com.hirehub.hirehub.repository.RoleRepository;
import com.hirehub.hirehub.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired                          // injected from SecurityConfig bean
    private BCryptPasswordEncoder passwordEncoder;

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
    }

    public User registerUser(User user) {
        return userRepository.save(user);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email).orElse(null);
    }

    public User login(String emailOrPhone, String password) {

        emailOrPhone = emailOrPhone.trim();

        User user;

        if (emailOrPhone.contains("@")) {
            user = userRepository.findByEmail(emailOrPhone.toLowerCase()).orElse(null);
        } else {
            user = userRepository.findByPhone(emailOrPhone).orElse(null);
        }

        // Use BCrypt matches() — never compare plain-text passwords
        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Invalid email/phone or password");
        }

        // 🛡️ Security Check: Prevent deactivated/blocked users from logging in
        if (!user.isActive()) {
            throw new RuntimeException("Your account has been deactivated by an administrator.");
        }

        return user;
    }

    public User register(RegisterRequest request) {

        String email = request.getEmail().trim().toLowerCase();
        String phone = request.getPhone().trim();

        // Check if email exists
        if (userRepository.findByEmail(email).isPresent()) {
            throw new RuntimeException("Email already exists");
        }

        // Check if phone exists
        if (userRepository.findByPhone(phone).isPresent()) {
            throw new RuntimeException("Phone already exists");
        }

        // 🛡️ Privilege Escalation Defense: Whitelist allowed public registration roles
        // Attackers cannot send "ADMIN" to become super-administrators
        String roleStr = (request.getRole() != null) ? request.getRole().trim().toUpperCase() : "USER";
        if (!roleStr.equals("USER") && !roleStr.equals("RECRUITER")) {
            roleStr = "USER";
        }

        // Look up role (supports both "USER" and "ROLE_USER" DB conventions)
        final String finalRoleName = roleStr;
        Role role = roleRepository.findByRoleName(finalRoleName)
                .or(() -> roleRepository.findByRoleName("ROLE_" + finalRoleName))
                .orElseThrow(() -> new RuntimeException("Role '" + finalRoleName + "' not found. Make sure roles are seeded."));

        User user = new User();
        user.setName(request.getName().trim());
        user.setEmail(email);
        // Hash the password before saving 🔐
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setPhone(phone);
        user.setActive(true);
        user.setRoles(Set.of(role));

        return userRepository.save(user);
    }

    // ✅ BLOCK USER (Admin) — sets isActive = false
    public User blockUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
        user.setActive(false);
        return userRepository.save(user);
    }

    // ✅ UNBLOCK USER (Admin) — sets isActive = true
    public User unblockUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
        user.setActive(true);
        return userRepository.save(user);
    }

    // ✅ UPDATE PROFILE — saves profile fields sent from profile-setup page
    public User updateProfile(Long userId, Map<String, String> body) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        // Candidate fields
        if (body.containsKey("headline"))       user.setHeadline(body.get("headline"));
        if (body.containsKey("skills"))         user.setSkills(body.get("skills"));
        if (body.containsKey("degree"))         user.setDegree(body.get("degree"));
        if (body.containsKey("college"))        user.setCollege(body.get("college"));
        if (body.containsKey("experience"))     user.setExperience(body.get("experience"));
        if (body.containsKey("expectedSalary")) user.setExpectedSalary(body.get("expectedSalary"));

        // Recruiter fields
        if (body.containsKey("companyName"))    user.setCompanyName(body.get("companyName"));
        if (body.containsKey("designation"))    user.setDesignation(body.get("designation"));
        if (body.containsKey("industry"))       user.setIndustry(body.get("industry"));
        if (body.containsKey("companySize"))    user.setCompanySize(body.get("companySize"));
        if (body.containsKey("companyWebsite")) user.setCompanyWebsite(body.get("companyWebsite"));

        return userRepository.save(user);
    }
}

