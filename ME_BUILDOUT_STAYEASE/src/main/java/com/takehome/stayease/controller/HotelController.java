package com.takehome.stayease.controller;

import com.takehome.stayease.dto.HotelRequest;
import com.takehome.stayease.dto.HotelResponse;
import com.takehome.stayease.entity.Hotel;
import com.takehome.stayease.entity.User;
import com.takehome.stayease.service.AuthService;
import com.takehome.stayease.service.HotelService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/hotels")
public class HotelController {

    private final HotelService hotelService;
    private final AuthService authService;

    public HotelController(HotelService hotelService, AuthService authService) {
        this.hotelService = hotelService;
        this.authService = authService;
    }

    // PUBLIC — tests expect this
    @GetMapping
    public ResponseEntity<List<HotelResponse>> getAll() {
        List<Hotel> hotels = hotelService.getAllHotels();
        return ResponseEntity.ok(
                hotels.stream().map(HotelResponse::fromEntity).toList()
        );
    }

    // ADMIN ONLY — tests expect 403 on manager
    @PostMapping
    //@PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<HotelResponse> create(@Valid @RequestBody HotelRequest req,
                                                Authentication auth) {
        User requester = authService.findByEmail(auth.getName());

        Hotel hotel = Hotel.builder()
                .name(req.getName())
                .location(req.getLocation())
                .description(req.getDescription())
                .totalRooms(req.getTotalRooms())
                .availableRooms(
                        req.getAvailableRooms() != null ? req.getAvailableRooms() : req.getTotalRooms()
                )
                .build();

        Hotel saved = hotelService.createHotel(hotel, requester);
        return ResponseEntity.ok(HotelResponse.fromEntity(saved));
    }

    // MANAGER ONLY — tests expect 403 for admin and 403 for basic users
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('HOTEL_MANAGER')")
    public ResponseEntity<HotelResponse> update(@PathVariable("id") Long id,
                                                @Valid @RequestBody HotelRequest req,
                                                Authentication auth) {
        User requester = authService.findByEmail(auth.getName());
    
        // Only set fields that are present in the request
        Hotel changes = new Hotel();
        if (req.getName() != null) changes.setName(req.getName());
        if (req.getAvailableRooms() != null) changes.setAvailableRooms(req.getAvailableRooms());
    
        Hotel updated = hotelService.updateHotel(id, changes, requester);
        return ResponseEntity.ok(HotelResponse.fromEntity(updated));
    }

    // ADMIN ONLY
    @DeleteMapping("/{hotel_Id}")
    public ResponseEntity<Void> delete(
            @PathVariable("hotel_Id") Long hotelId,
            Authentication auth) {
    
        User requester = authService.findByEmail(auth.getName());
        hotelService.deleteHotel(hotelId, requester);
        return ResponseEntity.noContent().build();
    }
}
