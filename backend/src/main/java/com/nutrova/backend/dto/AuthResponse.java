package com.nutrova.backend.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class AuthResponse {
    
    private String message;
    private boolean success;
    private UserResponse user;
    private String token;
    
    public AuthResponse(String message, boolean success) {
        this.message = message;
        this.success = success;
    }
    
    public AuthResponse(String message, boolean success, UserResponse user, String token) {
        this.message = message;
        this.success = success;
        this.user = user;
        this.token = token;
    }
}
