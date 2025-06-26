package ru.bell.javaBellSchoolMay25.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class AuthErrorController {

    @GetMapping("/api/auth/error")
    public ResponseEntity<Map<String, String>> handleUnauthenticated() {
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(Map.of(
                        "error", "Unauthorized",
                        "message", "Authentication required",
                        "loginUrl", "/api/auth/login"
                ));
    }

}
