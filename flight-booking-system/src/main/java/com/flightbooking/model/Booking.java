package com.flightbooking.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Document(collection = "bookings")
public class Booking {

    @Id
    private String id;

    // --- NEW / UPDATED FIELDS ---
    @Indexed // Add index for fast lookup
    private String userId; // (Username)
    
    @Indexed(unique = true) // Make sure this is unique
    private String bookingId; // The user-facing ID (e.g., FLT-ABC12)
    
    private String transactionId; // From the user's UPI app
    // --- END NEW / UPDATED FIELDS ---

    private String flightId;
    private String flightNumber;
    private String origin;
    private String destination;
    
    private int numberOfSeats;
    private BigDecimal totalPrice;
    private LocalDateTime bookingTime;

    private String passengerName;
    private String passengerEmail;
    private String passengerMobile;
    private String passengerPassport;
}