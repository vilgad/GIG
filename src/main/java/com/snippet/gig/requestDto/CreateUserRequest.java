package com.snippet.gig.requestDto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class CreateUserRequest {
    @NotBlank(message = "name cannot be empty")
    @Size(max = 100, message = "name must be at most 100 characters")
    private String name;

    @Past(message = "dob must be in the past")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dob;

    @NotBlank(message = "username cannot be empty")
    @Size(min = 6, max = 30, message = "username must be 6 to 30 characters")
    @Pattern(regexp = "^[A-Za-z0-9_.-]+$", message = "username can contain only letters, digits, '.', '_' and '-'")
    private String username;

    @NotBlank(message = "email cannot be empty")
    @Email(message = "provide a valid email address")
    @Size(max = 254, message = "email is too long")
    private String email;

    @NotBlank(message = "password cannot be empty")
    @Size(min = 8, max = 72, message = "password must be 8 to 72 characters")
    private String password;
}
