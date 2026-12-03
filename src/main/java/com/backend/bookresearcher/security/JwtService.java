package com.backend.bookresearcher.security;

import com.backend.bookresearcher.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class JwtService {

    private final JwtEncoder jwtEncoder;

    private final long expiration = 3600; // 1 hora em segundos

    public String gerarToken(User user) {
        Instant now = Instant.now();

        JwsHeader header = JwsHeader
                .with(MacAlgorithm.HS256)
                .build();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("bookshelf-api")
                .issuedAt(now)
                .expiresAt(now.plusSeconds(expiration))
                .subject(user.getEmail())
                .claim("userId", user.getId())
                .claim("roles", List.of("ROLE_" + user.getRole().name()))
                .build();

        return jwtEncoder.encode(
                JwtEncoderParameters.from(header, claims)
        ).getTokenValue();
    }
}
