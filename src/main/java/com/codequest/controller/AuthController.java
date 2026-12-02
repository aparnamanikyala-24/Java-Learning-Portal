package com.codequest.controller;

import com.codequest.model.User;
import com.codequest.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody User user) {
        if (user.getEmail() == null || user.getPassword() == null || user.getEmail().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Email and password are required."));
        }
        if (userRepository.findByEmail(user.getEmail().trim()).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Email already registered. Please log in."));
        }
        user.setEmail(user.getEmail().trim());
        user.setPoints(0);
        User saved = userRepository.save(user);
        return ResponseEntity.ok(saved);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credentials) {
        String email = credentials.get("email");
        String password = credentials.get("password");

        Optional<User> existingUser = userRepository.findByEmail(email != null ? email.trim() : "");
        if (existingUser.isPresent() && existingUser.get().getPassword().equals(password)) {
            return ResponseEntity.ok(existingUser.get());
        }
        return ResponseEntity.status(401).body(Map.of("message", "Invalid email or password."));
    }

    @PostMapping("/add-points/{userId}")
    public ResponseEntity<?> addPoints(@PathVariable Long userId, @RequestBody Map<String, Integer> payload) {
        return userRepository.findById(userId).map(user -> {
            user.setPoints(user.getPoints() + payload.getOrDefault("points", 10));
            return ResponseEntity.ok(userRepository.save(user));
        }).orElse(ResponseEntity.notFound().build());
    }
}
