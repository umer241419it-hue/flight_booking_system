package com.flightbooking.controller;

import com.flightbooking.model.Flight;
import com.flightbooking.repository.FlightRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * This is the REST API controller that your JavaScript frontend will call.
 */
@RestController
@RequestMapping("/api/flights") // All endpoints in this class start with /api/flights
@RequiredArgsConstructor
public class FlightController {

    private final FlightRepository flightRepository;

    /**
     * Endpoint to get all available flights.
     * Your frontend will fetch data from GET http://localhost:8080/api/flights
     */
    @GetMapping
    public List<Flight> getAllFlights() {
        // This finds all flights in the database and returns them as JSON
        return flightRepository.findAll();
    }
}