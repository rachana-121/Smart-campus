package com.campus.smartcampus.controller;

import com.campus.smartcampus.exception.InvalidDurationException;
import com.campus.smartcampus.model.User;
import com.campus.smartcampus.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepo;
    private final PasswordEncoder encoder;

    public AuthController(UserRepository userRepo, PasswordEncoder encoder) {
        this.userRepo = userRepo;
        this.encoder = encoder;
    }

    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody Map<String, String> body) {
        String name = body.get("name");
        String email = body.get("email");
        String password = body.get("password");

        if (userRepo.existsByEmail(email)) {
            throw new InvalidDurationException("An account with this email already exists.");
        }

        User user = new User(name, email, encoder.encode(password), "STUDENT");
        userRepo.save(user);

        Map<String, Object> res = new HashMap<>();
        res.put("message", "Student registered successfully!");
        res.put("email", user.getEmail());
        res.put("role", user.getRole());
        return res;
    }

    @GetMapping("/me")
    public Map<String, Object> me(Authentication auth) {
        User user = userRepo.findByEmail(auth.getName()).orElseThrow();
        Map<String, Object> res = new HashMap<>();
        res.put("id", user.getId());
        res.put("name", user.getName());
        res.put("email", user.getEmail());
        res.put("role", user.getRole());
        return res;
    }
}