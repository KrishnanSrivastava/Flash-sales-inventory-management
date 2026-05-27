// server/src/main/java/com/flashsale/service/AuthService.java

package com.flashsale.service;

import com.flashsale.config.JwtConfig;
import com.flashsale.dto.LoginRequest;
import com.flashsale.entity.User;
import com.flashsale.repository.UserRepository;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Service
public class AuthService {

    private final JwtConfig jwtConfig;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final Key signingKey;

    public AuthService(JwtConfig jwtConfig, PasswordEncoder passwordEncoder, UserRepository userRepository) {
        this.jwtConfig = jwtConfig;
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
        this.signingKey = Keys.hmacShaKeyFor(jwtConfig.getSecret().getBytes(StandardCharsets.UTF_8));
    }

    public String authenticateAndGenerateToken(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BadCredentialsException("Invalid username or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BadCredentialsException("Invalid username or password");
        }

        return generateToken(user.getUsername(), user.getId());
    }

    private String generateToken(String username, Long userId) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);

        long nowMillis = System.currentTimeMillis();
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(username)
                .setIssuedAt(new Date(nowMillis))
                .setExpiration(new Date(nowMillis + jwtConfig.getExpirationMs()))
                .signWith(signingKey, SignatureAlgorithm.HS256)
                .compact();
    }
}