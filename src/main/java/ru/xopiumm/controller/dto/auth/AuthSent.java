package ru.xopiumm.controller.dto.auth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.xopiumm.model.Role;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AuthSent {
    private String token;
    private String username;
    private Role role;
}
