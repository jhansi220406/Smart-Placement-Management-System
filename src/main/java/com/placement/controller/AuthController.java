
package com.placement.controller;

import com.placement.dto.RegisterRequest;
import com.placement.dto.loginRequest;
import com.placement.model.Student;
import com.placement.service.PlacementService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.util.Map;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final PlacementService service;
    private final PasswordEncoder encoder;

    public AuthController(PlacementService service, PasswordEncoder encoder) {
        this.service = service;
        this.encoder = encoder;
    }

    @PostMapping("/register")
    public Map<String, Object> register(
            @Valid @RequestBody RegisterRequest request) {

        Student student = service.register(request, encoder);

        return Map.of(
            "id", student.getId(),
            "fullName", student.getFullName(),
            "email", student.getEmail(),
            "role", student.getRole()
        );
    }

    @PostMapping("/login")
    public Map<String, Object> login(
            @Valid @RequestBody loginRequest request,
            HttpSession session) {

        Student student = service.login(request, encoder);

        session.setAttribute("studentEmail", student.getEmail());
        session.setAttribute("studentRole", student.getRole().name());

        return Map.of(
            "id", student.getId(),
            "fullName", student.getFullName(),
            "email", student.getEmail(),
            "role", student.getRole()
        );
    }

    @PostMapping("/logout")
    public Map<String, String> logout(HttpSession session) {
        session.invalidate();
        return Map.of("message", "Logged out successfully");
    }
}
