package com.takehome.stayease.controller;

import com.takehome.stayease.dto.BookingRequest;
import com.takehome.stayease.entity.Booking;
import com.takehome.stayease.entity.User;
import com.takehome.stayease.service.AuthService;
import com.takehome.stayease.service.BookingService;
import com.takehome.stayease.config.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;
    private final AuthService authService;
    private final JwtUtil jwtUtil;

    public BookingController(BookingService bookingService, AuthService authService, JwtUtil jwtUtil) {
        this.bookingService = bookingService;
        this.authService = authService;
        this.jwtUtil = jwtUtil;
    }

    private User getUserFromToken(String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        String email = jwtUtil.validateToken(token).getBody().getSubject();
        return authService.findByEmail(email);
    }

    @PostMapping("/{hotelId}")
    public ResponseEntity<?> createBooking(@PathVariable Long hotelId,
                                           @RequestBody BookingRequest req,
                                           @RequestHeader("Authorization") String authHeader) {
        User requester = getUserFromToken(authHeader);

        LocalDate checkIn;
        LocalDate checkOut;
        try {
            checkIn = LocalDate.parse(req.getCheckInDate());
            checkOut = LocalDate.parse(req.getCheckOutDate());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Dates must be in format yyyy-MM-dd");
        }

        Booking booking = bookingService.bookRoom(hotelId, checkIn, checkOut, requester);

        return ResponseEntity.ok(Map.of(
                "bookingId", booking.getId(),
                "hotelId", booking.getHotel().getId(),
                "checkInDate", booking.getCheckInDate().toString(),
                "checkOutDate", booking.getCheckOutDate().toString()
        ));
    }

    @GetMapping("/{bookingId}")
    public ResponseEntity<?> getBooking(@PathVariable Long bookingId,
                                        @RequestHeader("Authorization") String authHeader) {
        getUserFromToken(authHeader); // just to ensure user is authenticated
        Booking booking = bookingService.getBooking(bookingId);
        return ResponseEntity.ok(Map.of(
                "bookingId", booking.getId(),
                "hotelId", booking.getHotel().getId(),
                "checkInDate", booking.getCheckInDate().toString(),
                "checkOutDate", booking.getCheckOutDate().toString()
        ));
    }

    @DeleteMapping("/{bookingId}")
    public ResponseEntity<?> cancelBooking(@PathVariable Long bookingId,
                                           @RequestHeader("Authorization") String authHeader) {
        User requester = getUserFromToken(authHeader);
        bookingService.cancelBooking(bookingId, requester);
        return ResponseEntity.noContent().build();
    }
}