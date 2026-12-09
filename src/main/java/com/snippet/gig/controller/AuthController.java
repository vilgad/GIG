package com.snippet.gig.controller;


import com.snippet.gig.requestDto.LoginRequest;
import com.snippet.gig.response.ApiResponse;
import com.snippet.gig.response.JwtResponse;
import com.snippet.gig.security.jwt.JwtUtils;
import com.snippet.gig.security.jwt.LoginAttemptService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("${api.prefix}/auth")
@Tag(name = "Login APIs")
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final LoginAttemptService loginAttempts;

    @Autowired
    public AuthController(AuthenticationManager authenticationManager, JwtUtils jwtUtils, LoginAttemptService loginAttempts) {
        this.authenticationManager = authenticationManager;
        this.jwtUtils = jwtUtils;
        this.loginAttempts = loginAttempts;
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse> login(@Valid @RequestBody LoginRequest request) {
        String id = request.getEmail();
        if (loginAttempts.isBlocked(id)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .header(HttpHeaders.RETRY_AFTER, "900")
                    .body(new ApiResponse("Too many failed attempts. Try again later.", null));
        }
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(id, request.getPassword()));
            loginAttempts.recordSuccess(id);
            SecurityContextHolder.getContext().setAuthentication(authentication);
            JwtResponse jwt = jwtUtils.generateTokenForUser(authentication);
            return ResponseEntity.ok(new ApiResponse("Login Success!", jwt));
        } catch (AuthenticationException e) {
            loginAttempts.recordFailure(id);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse("Invalid credentials", null));
        }
    }
}
