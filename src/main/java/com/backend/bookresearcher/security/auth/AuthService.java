package com.backend.bookresearcher.security.auth;

import com.backend.bookresearcher.dto.Auth.AuthResult;
import com.backend.bookresearcher.dto.Auth.LoginRequestDTO;
import com.backend.bookresearcher.dto.Auth.LoginResponseDTO;
import com.backend.bookresearcher.entity.User;
import com.backend.bookresearcher.repository.UserRepository;
import com.backend.bookresearcher.security.JwtService;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository usuarioRepository;
    private final JwtService jwtService;

    @Transactional(readOnly = true)
    public AuthResult login(LoginRequestDTO dto) {

        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                dto.getEmail(),
                                dto.getPassword()
                        )
                );

        User user = usuarioRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Usuário autenticado não encontrado"
                        )
                );

        String token = jwtService.gerarToken(user);

        LoginResponseDTO userDTO = new LoginResponseDTO(
                user.getId(),
                user.getName(),
                user.getEmail()
        );

        return new AuthResult(token, userDTO);
    }
}

