package com.flightbooking.controller;

import com.flightbooking.model.Booking;
import com.flightbooking.model.Flight;
import com.flightbooking.repository.BookingRepository;
import com.flightbooking.repository.FlightRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List; // Import List
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingRepository bookingRepository;
    private final FlightRepository flightRepository;

    /**
     * Updated DTO to include the new IDs
     */
    record BookingRequest(
        String flightId,
        String passengerName,
        String passengerEmail,
        String passengerMobile,
        String passengerPassport,
        String bookingId,     // <-- NEW
        String transactionId  // <-- NEW
    ) {}

    @PostMapping
    @Transactional
    public ResponseEntity<?> createBooking(@RequestBody BookingRequest request, Authentication authentication) {
        
        String username = authentication.getName();
        
        // --- Check if Booking ID is already used ---
        if (bookingRepository.findByBookingId(request.bookingId()).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", "Booking ID already exists."));
        }

        Optional<Flight> optionalFlight = flightRepository.findById(request.flightId());
        if (optionalFlight.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Flight not found."));
        }

        Flight flight = optionalFlight.get();

        if (flight.getAvailableSeats() <= 0) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "No available seats on this flight."));
        }

        flight.setAvailableSeats(flight.getAvailableSeats() - 1);
        flightRepository.save(flight);

        Booking newBooking = new Booking();
        newBooking.setUserId(username);
        newBooking.setFlightId(flight.getId());
        newBooking.setFlightNumber(flight.getFlightNumber());
        newBooking.setOrigin(flight.getOrigin());
        newBooking.setDestination(flight.getDestination());
        newBooking.setBookingTime(LocalDateTime.now());
        
        newBooking.setPassengerName(request.passengerName());
        newBooking.setPassengerEmail(request.passengerEmail());
        newBooking.setPassengerMobile(request.passengerMobile());
        newBooking.setPassengerPassport(request.passengerPassport());
        
        // --- Save the new IDs ---
        newBooking.setBookingId(request.bookingId());
        newBooking.setTransactionId(request.transactionId());
        // ---
        
        newBooking.setNumberOfSeats(1);
        newBooking.setTotalPrice(flight.getPrice());

        Booking savedBooking = bookingRepository.save(newBooking);

        return ResponseEntity.status(HttpStatus.CREATED).body(savedBooking);
    }

    /**
     * --- NEW ENDPOINT FOR BOOKING HISTORY ---
     * Fetches all bookings for the currently logged-in user.
     */
    @GetMapping("/my-history")
    public ResponseEntity<List<Booking>> getMyBookings(Authentication authentication) {
        String username = authentication.getName();
        // Find all bookings by the username (userId)
        List<Booking> myBookings = bookingRepository.findByUserId(username);
        return ResponseEntity.ok(myBookings);
    }
}