package ru.xopiumm.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import ru.xopiumm.controller.dto.auth.AuthSent;
import ru.xopiumm.model.Role;
import ru.xopiumm.model.User;
import ru.xopiumm.security.JwtService;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserService userService;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthSent register(String username, String password, Role role, Long ownerId) {
        User user = userService.createUser(
                username,
                password,
                role != null ? role : Role.USER,
                ownerId
        );
        
        String token = jwtService.generateToken(user);
        
        return AuthSent.builder()
                .token(token)
                .username(user.getUsername())
                .role(user.getRole())
                .build();
    }

    public AuthSent login(String username, String password) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        username,
                        password
                )
        );
        
        SecurityContextHolder.getContext().setAuthentication(authentication);
        User user = (User) authentication.getPrincipal();
        
        String token = jwtService.generateToken(user);
        
        return AuthSent.builder()
                .token(token)
                .username(user.getUsername())
                .role(user.getRole())
                .build();
    }
}
