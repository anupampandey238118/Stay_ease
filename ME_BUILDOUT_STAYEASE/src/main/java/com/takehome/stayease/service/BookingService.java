package com.takehome.stayease.service;

import com.takehome.stayease.entity.*;
import com.takehome.stayease.exception.ResourceNotFoundException;
import com.takehome.stayease.exception.UnauthorizedException;
import com.takehome.stayease.repository.*;
import org.slf4j.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;

@Service
public class BookingService {
    private static final Logger log = LoggerFactory.getLogger(BookingService.class);
    private final BookingRepository bookingRepository;
    private final HotelRepository hotelRepository;

    public BookingService(BookingRepository bookingRepository, HotelRepository hotelRepository) {
        this.bookingRepository = bookingRepository;
        this.hotelRepository = hotelRepository;
    }

    @Transactional
    public Booking bookRoom(Long hotelId, LocalDate checkIn, LocalDate checkOut, User requester) {

        if (!requester.getRole().name().equals("CUSTOMER")) {
            throw new UnauthorizedException("Only customers can book rooms");
        }

        if (!checkIn.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Check-in must be a future date");
        }

        if (!checkOut.isAfter(checkIn)) {
            throw new IllegalArgumentException("Check-out must be after check-in");
        }

        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found"));

        if (hotel.getAvailableRooms() <= 0) {
            throw new ResourceNotFoundException("No rooms available");
        }

        // decrement available rooms
        hotel.setAvailableRooms(hotel.getAvailableRooms() - 1);
        hotelRepository.save(hotel);

        Booking booking = Booking.builder()
                .user(requester)
                .hotel(hotel)
                .checkInDate(checkIn)
                .checkOutDate(checkOut)
                .createdAt(OffsetDateTime.now())
                .build();

        Booking saved = bookingRepository.save(booking);
        log.info("Booking created: id={} by user={}", saved.getId(), requester.getEmail());
        return saved;
    }

    public Booking getBooking(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
    }

    @Transactional
    public void cancelBooking(Long id, User requester) {
        if (!requester.getRole().name().equals("HOTEL_MANAGER")) {
            throw new UnauthorizedException("Only managers can cancel bookings");
        }

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        Hotel hotel = booking.getHotel();
        hotel.setAvailableRooms(hotel.getAvailableRooms() + 1);
        hotelRepository.save(hotel);

        bookingRepository.delete(booking);
        log.info("Booking cancelled: id={}", id);
    }
}
