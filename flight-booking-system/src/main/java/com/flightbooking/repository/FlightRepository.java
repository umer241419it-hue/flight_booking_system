package com.flightbooking.repository;

import com.flightbooking.model.Flight;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

/**
 * Repository for Flight documents
 */
public interface FlightRepository extends MongoRepository<Flight, String> {
    // Spring Data will auto-implement this method!
    List<Flight> findByOriginAndDestination(String origin, String destination);
}

