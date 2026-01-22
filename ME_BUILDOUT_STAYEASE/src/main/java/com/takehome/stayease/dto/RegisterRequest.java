package com.takehome.stayease.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class RegisterRequest {
    @Email @NotBlank
    private String email;

    @NotBlank
    @Size(min = 8)
    private String password;

    @NotBlank
    private String firstName;

    private String lastName;

    // optional role string - values: CUSTOMER, HOTEL_MANAGER, ADMIN
    private String role;
}
