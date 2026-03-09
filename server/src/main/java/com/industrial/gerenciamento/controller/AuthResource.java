package com.industrial.gerenciamento.controller;

import com.industrial.gerenciamento.records.LoginDTO;
import com.industrial.gerenciamento.records.LoginRequest;
import com.industrial.gerenciamento.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthResource {

    private final AuthService service;

    public AuthResource(AuthService service) {
        this.service = service;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginDTO> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(service.login(request));
    }

    @PostMapping("/register")
    public ResponseEntity<LoginDTO> register(@RequestBody LoginRequest request) {
        return ResponseEntity.status(201).body(service.register(request));
    }
}
