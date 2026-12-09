package com.snippet.gig.request;

import jakarta.validation.constraints.NotBlank;

public class LoginRequest {
    @NotBlank(message = "Invalid credentials")
    private String username;

    @NotBlank(message = "Invalid credentials")
    private String password;

    public @NotBlank(message = "Invalid credentials") String getUsername() {
        return username;
    }

    public void setUsername(@NotBlank(message = "Invalid credentials") String username) {
        this.username = username;
    }

    public @NotBlank(message = "Invalid credentials") String getPassword() {
        return password;
    }

    public void setPassword(@NotBlank(message = "Invalid credentials") String password) {
        this.password = password;
    }
}
