package com.takehome.stayease.dto;

import jakarta.validation.constraints.Min;
import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class HotelRequest {

    private String name;
    private String location;
    private String description;

    @Min(1)
    private Integer totalRooms;

    private Integer availableRooms;
}
