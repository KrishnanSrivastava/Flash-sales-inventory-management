// server/src/main/java/com/flashsale/controller/AuthController.java

package com.flashsale.controller;

import com.flashsale.dto.LoginRequest;
import com.flashsale.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Public endpoint for user authentication.
 * Bypasses JWT and Bot filters to allow initial login.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        try {
            String token = authService.authenticateAndGenerateToken(request);
            
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "token", token,
                    "message", "Authentication successful"
            ));
            
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                    "success", false,
                    "error", "Invalid credentials"
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "error", "An error occurred during login"
            ));
        }
    }
}