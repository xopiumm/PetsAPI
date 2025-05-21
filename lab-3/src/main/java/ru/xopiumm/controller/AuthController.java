package ru.xopiumm.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.xopiumm.controller.dto.auth.AuthSent;
import ru.xopiumm.model.Role;
import ru.xopiumm.service.AuthService;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<AuthSent> register(
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam(required = false) Role role,
            @RequestParam(required = false) Long ownerId) {

        return ResponseEntity.ok(authService.register(username, password, role, ownerId));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthSent> login(
            @RequestParam String username,
            @RequestParam String password) {

        return ResponseEntity.ok(authService.login(username, password));
    }
}
