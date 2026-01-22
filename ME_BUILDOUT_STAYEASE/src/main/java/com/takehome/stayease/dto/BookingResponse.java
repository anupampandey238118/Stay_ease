package com.takehome.stayease.dto;

import lombok.*;

@Getter @Setter @AllArgsConstructor @NoArgsConstructor
public class BookingResponse {
    private Long bookingId;
    private Long hotelId;
    private String checkInDate;
    private String checkOutDate;
}
