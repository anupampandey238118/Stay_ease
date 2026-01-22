package com.takehome.stayease.service;

import com.takehome.stayease.entity.Hotel;
import com.takehome.stayease.entity.User;
import com.takehome.stayease.entity.Role;
import com.takehome.stayease.exception.ResourceNotFoundException;
import com.takehome.stayease.exception.UnauthorizedException;
import com.takehome.stayease.repository.HotelRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class HotelService {

    @Autowired
    private HotelRepository hotelRepository;

    private static final Logger logger = LoggerFactory.getLogger(HotelService.class);

    @Transactional
    public Hotel createHotel(Hotel hotel, User requester) {
        
        if(requester.getRole() != Role.ADMIN) {
            throw new UnauthorizedException("Only admins can create hotels");
        }

       
        if (hotel.getAvailableRooms() == null) {
            hotel.setAvailableRooms(hotel.getTotalRooms());
        }

        logger.info("Hotel '{}' created by {}", hotel.getName(), requester.getEmail());
        return hotelRepository.save(hotel);
    }

    public List<Hotel> getAllHotels() {
        return hotelRepository.findAll();
    }

    @Transactional
public Hotel updateHotel(Long id, Hotel changes, User requester) {
    // Ensure only manager can update hotels
    checkRole(requester, Role.HOTEL_MANAGER, "Only managers can update hotels");

    Hotel hotel = hotelRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Hotel not found"));

    if (changes.getName() != null) hotel.setName(changes.getName());
    if (changes.getAvailableRooms() != null) hotel.setAvailableRooms(changes.getAvailableRooms());

    return hotelRepository.save(hotel);
}

    @Transactional
    public void deleteHotel(Long id, User requester) {
        checkRole(requester, Role.ADMIN, "Only admins can delete hotels");

        if (!hotelRepository.existsById(id)) {
            throw new ResourceNotFoundException("Hotel not found");
        }

        hotelRepository.deleteById(id);
        logger.info("Hotel with id {} deleted by {}", id, requester.getEmail());
    }

    public Hotel getById(Long id) {
        return hotelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found"));
    }

    private void checkRole(User requester, Role requiredRole, String message) {
        if (requester.getRole() != requiredRole) {
            throw new UnauthorizedException(message);
        }
    }
}