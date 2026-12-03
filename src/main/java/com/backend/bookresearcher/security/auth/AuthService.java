package com.backend.bookresearcher.security.auth;

import com.backend.bookresearcher.dto.Auth.AuthResult;
import com.backend.bookresearcher.dto.Auth.LoginRequestDTO;
import com.backend.bookresearcher.dto.Auth.LoginResponseDTO;
import com.backend.bookresearcher.dto.user.RegisterRequestDTO;
import com.backend.bookresearcher.dto.user.UserResponseDTO;
import com.backend.bookresearcher.entity.User;
import com.backend.bookresearcher.enums.UserRole;
import com.backend.bookresearcher.exception.ConflictException;
import com.backend.bookresearcher.repository.UserRepository;
import com.backend.bookresearcher.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserResponseDTO register(RegisterRequestDTO dto) {

        if (userRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new ConflictException("Já existe um usuário com este e-mail.");
        }

        User user = new User();
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());

        user.setPassword(passwordEncoder.encode(dto.getPassword()));

        user.setRole(UserRole.USER);

        return new UserResponseDTO(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public AuthResult login(LoginRequestDTO dto) {

        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                dto.getEmail(),
                                dto.getPassword()
                        )
                );

        User user = userRepository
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

    @Transactional(readOnly = true)
    public LoginResponseDTO me(Authentication authentication) {

        User user = userRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Usuário não encontrado"
                        )
                );

        return new LoginResponseDTO(
                user.getId(),
                user.getName(),
                user.getEmail()
        );
    }

    public ResponseCookie logout() {
        return ResponseCookie.from("token", "")
                .httpOnly(true)
                .secure(false) // true em produção com HTTPS
                .path("/")
                .maxAge(0)
                .sameSite("Lax")
                .build();
    }
}

