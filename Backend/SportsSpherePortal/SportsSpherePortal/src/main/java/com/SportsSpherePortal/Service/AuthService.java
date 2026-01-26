package com.SportsSpherePortal.Service;

import com.SportsSpherePortal.Entity.User;
import com.SportsSpherePortal.Repository.UserRepository;
import com.SportsSpherePortal.Util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AuthService {

    @Autowired
    private AuthenticationManager authManager;

    @Autowired
    private UserRepository repo;

    @Autowired
    private PasswordEncoder encoder;

    @Autowired
    private com.SportsSpherePortal.Util.JwtUtil jwtUtil;

    public String register(User user) {
        user.setPassword(encoder.encode(user.getPassword()));
        repo.save(user);
        return "User registered successfully!";
    }

    public String login(String email, String password) {
        authManager.authenticate(new UsernamePasswordAuthenticationToken(email, password));
        User user = repo.findByEmail(email).orElseThrow();
        // Pass user.getId() along with email and role to generateToken
        return jwtUtil.generateToken(user.getId(), email, user.getRole());
    }

    public Optional<User> findUserById(Long id) {
        return repo.findById(id);
    }

    public List<User> getAllNonAdminUsers() {
        // The role check is case-sensitive based on your entity definition.
        // Assuming roles are stored as "Admin", "Student", "Coordinator", etc.
        return repo.findByRoleNot("Admin");
    }

    public List<User> getAllAdminUsers() {
        // The role check is case-sensitive based on your entity definition.
        // Assuming roles are stored as "Admin", "Student", "Coordinator", etc.
        return repo.findByRole("Admin");
    }

    public List<User> getAllCoordinatorUsers() {
        // The role check is case-sensitive based on your entity definition.
        // Assuming roles are stored as "Admin", "Student", "Coordinator", etc.
        return repo.findByRole("Coordinator");
    }


}
