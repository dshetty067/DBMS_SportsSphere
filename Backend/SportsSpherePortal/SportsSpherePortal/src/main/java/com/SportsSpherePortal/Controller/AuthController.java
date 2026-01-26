package com.SportsSpherePortal.Controller;

import com.SportsSpherePortal.Entity.User;
import com.SportsSpherePortal.Repository.UserRepository;
import com.SportsSpherePortal.Service.AuthService;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository repo;

    @Autowired
    private PasswordEncoder encoder;

    @PostMapping("/register")
    public String register(@RequestBody User user) {
        return authService.register(user);
    }

    @PostMapping("/login")
    public String login(@RequestBody LoginRequest req) {
        return authService.login(req.getEmail(), req.getPassword());
    }

    @GetMapping("/user/{id}")
    public ResponseEntity<?> getUserById(@PathVariable Long id) {
        Optional<User> user = authService.findUserById(id);
        if (user.isPresent()) {
            return ResponseEntity.ok(user.get());
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
        }
    }

    @PutMapping("/update-user/{id}")
    public ResponseEntity<?> updateUser(
            @PathVariable Long id,
            @RequestBody User updatedUserData) {

        Optional<User> existingUserOpt = authService.findUserById(id);

        if (existingUserOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("User not found");
        }

        User existingUser = existingUserOpt.get();

        // --- Update only the fields you want to allow updating ---
        if (updatedUserData.getName() != null) {
            existingUser.setName(updatedUserData.getName());
        }
        if (updatedUserData.getGender() != null) {
            existingUser.setGender(updatedUserData.getGender());
        }
        if (updatedUserData.getDepartment() != null) {
            existingUser.setDepartment(updatedUserData.getDepartment());
        }
        if (updatedUserData.getAcademicYear() != null) {
            existingUser.setAcademicYear(updatedUserData.getAcademicYear());
        }
        if (updatedUserData.getUsn() != null) {
            existingUser.setUsn(updatedUserData.getUsn());
        }
        if (updatedUserData.getSportsInterested() != null) {
            existingUser.setSportsInterested(updatedUserData.getSportsInterested());
        }

        existingUser.setUpdatedAt(new Date());

        repo.save(existingUser);

        return ResponseEntity.ok(existingUser);
    }

    @GetMapping("/user/students")
    public ResponseEntity<List<User>> getNonAdminUsers() {
        List<User> users = authService.getAllNonAdminUsers();

        if (users.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(users);
    }

    @GetMapping("/user/admins")
    public ResponseEntity<List<User>> getAdminUsers() {
        List<User> users = authService.getAllAdminUsers();

        if (users.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(users);
    }

    @GetMapping("/user/coordinators")
    public ResponseEntity<List<User>> getCoordinatorUsers() {
        List<User> users = authService.getAllCoordinatorUsers();

        if (users.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(users);
    }


    //Verify user by password
    @PostMapping("/user/{id}/verify-password")
    public ResponseEntity<?> verifyPassword(
            @PathVariable Long id,
            @RequestBody Map<String, String> requestBody) {

        String enteredPassword = requestBody.get("password");

        if (enteredPassword == null || enteredPassword.isEmpty()) {
            return ResponseEntity.badRequest().body("Password is required");
        }

        Optional<User> optionalUser = authService.findUserById(id);

        if (optionalUser.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("User not found");
        }

        User user = optionalUser.get();

        // Compare entered password with encoded password
        boolean isMatch = encoder.matches(enteredPassword, user.getPassword());

        if (isMatch) {
            return ResponseEntity.ok("Password verified successfully");
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid password");
        }
    }


    @Data
    public static class LoginRequest {
        private String email;
        private String password;
    }
}
