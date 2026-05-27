// server/src/main/java/com/flashsale/dto/LoginRequest.java

package com.flashsale.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO for incoming login requests.
 * Uses Jakarta validation to reject bad requests before they hit the service layer.
 */
public class LoginRequest {

    @NotBlank(message = "Username cannot be empty")
    private String username;

    @NotBlank(message = "Password cannot be empty")
    private String password;

    // Constructors
    public LoginRequest() {}

    public LoginRequest(String username, String password) {
        this.username = username;
        this.password = password;
    }

    // Getters and Setters
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}