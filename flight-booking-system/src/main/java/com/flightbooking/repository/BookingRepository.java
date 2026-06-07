package com.flightbooking.repository;

import com.flightbooking.model.Booking;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;
import java.util.Optional; // Import Optional

/**
 * Repository for Booking documents
 */
public interface BookingRepository extends MongoRepository<Booking, String> {
    
    // This was already here:
    List<Booking> findByUserId(String userId);

    // --- NEW METHOD ---
    // To check for duplicate user-facing booking IDs
    Optional<Booking> findByBookingId(String bookingId);
}