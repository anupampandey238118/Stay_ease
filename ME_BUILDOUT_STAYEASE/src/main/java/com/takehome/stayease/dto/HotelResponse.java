package com.takehome.stayease.dto;

import com.takehome.stayease.entity.Hotel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class HotelResponse {

    private Long id;
    private String name;
    private String location;
    private String description;
    private Integer totalRooms;
    private Integer availableRooms;

    public static HotelResponse fromEntity(Hotel hotel) {
        if (hotel == null) return null;

        return HotelResponse.builder()
                .id(hotel.getId())
                .name(hotel.getName())
                .location(hotel.getLocation())
                .description(hotel.getDescription())
                .totalRooms(hotel.getTotalRooms())
                .availableRooms(hotel.getAvailableRooms())
                .build();
    }
}
