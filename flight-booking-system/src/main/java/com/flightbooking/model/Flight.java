package com.flightbooking.model;

import lombok.Data;
// import lombok.Builder; // <-- REMOVED to fix build error
// import lombok.NoArgsConstructor; // <-- REMOVED
import lombok.AllArgsConstructor; // <-- This one stays
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
// @Builder // <-- REMOVED
@AllArgsConstructor // <-- We will use this constructor
@Document(collection = "flights")
public class Flight {

    @Id
    private String id;

    private String flightNumber;
    private String origin;
    private String destination;
    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;
    private BigDecimal price;
    private int totalSeats;
    private int availableSeats;

    // We MUST add a default constructor for Spring Data to use
    public Flight() {}
}