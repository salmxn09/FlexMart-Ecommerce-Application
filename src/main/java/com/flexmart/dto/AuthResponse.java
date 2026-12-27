package com.flexmart.dto;

public class AuthResponse {

    private String token;
    private String tokenType;
    private String email;

    public AuthResponse() {}

    public AuthResponse(String token, String email) {
        this.token = token;
        this.tokenType = "Bearer";
        this.email = email;
    }

    public String getToken() {
        return token;
    }

    public String getTokenType() {
        return tokenType;
    }

    public String getEmail() {
        return email;
    }
}