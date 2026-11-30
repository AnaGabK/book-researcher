package com.backend.bookresearcher.dto.Auth;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AuthResult {
    private String token;
    private LoginResponseDTO user;
}
