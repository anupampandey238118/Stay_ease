package com.takehome.stayease.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class BookingRequest {
    @NotBlank
    // expected yyyy-MM-dd
    private String checkInDate;

    @NotBlank
    private String checkOutDate;
}
