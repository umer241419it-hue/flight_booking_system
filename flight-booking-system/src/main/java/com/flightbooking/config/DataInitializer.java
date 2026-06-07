package com.flightbooking.config;

import com.flightbooking.model.Flight;
import com.flightbooking.repository.FlightRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final FlightRepository flightRepository;

    @Override
    public void run(String... args) throws Exception {
        if (flightRepository.count() == 0) {
            System.out.println("No flights found. Seeding database with sample flights...");
            LocalDateTime now = LocalDateTime.now();

            // We are now using new Flight(...) instead of the builder.
            // This bypasses the Lombok builder error completely.
            List<Flight> sampleFlights = List.of(
                // We pass 'null' for the ID because MongoDB will generate it.
                new Flight(null, "AI-202", "New Delhi (DEL)", "Mumbai (BOM)", now.plusDays(1).withHour(8).withMinute(0), now.plusDays(1).withHour(10).withMinute(15), new BigDecimal("7500.00"), 180, 180),
                new Flight(null, "6E-555", "Mumbai (BOM)", "New Delhi (DEL)", now.plusDays(1).withHour(11).withMinute(0), now.plusDays(1).withHour(13).withMinute(5), new BigDecimal("7200.00"), 180, 180),
                new Flight(null, "UK-901", "Bengaluru (BLR)", "Chennai (MAA)", now.plusDays(1).withHour(7).withMinute(30), now.plusDays(1).withHour(8).withMinute(30), new BigDecimal("3500.00"), 150, 150),
                new Flight(null, "SG-101", "Chennai (MAA)", "Bengaluru (BLR)", now.plusDays(1).withHour(10).withMinute(0), now.plusDays(1).withHour(11).withMinute(5), new BigDecimal("3600.00"), 150, 150),
                new Flight(null, "AA-100", "Mumbai (BOM)", "Los Angeles (LAX)", now.plusDays(2).withHour(9).withMinute(0), now.plusDays(2).withHour(12).withMinute(30), new BigDecimal("45660.00"), 220, 220),
                new Flight(null, "UA-210", "Chicago (ORD)", "New Delhi (DEL)", now.plusDays(2).withHour(14).withMinute(0), now.plusDays(2).withHour(19).withMinute(45), new BigDecimal("18000.00"), 190, 190),
                new Flight(null, "DL-450", "Chennai (MAA)", "New York (JFK)", now.plusDays(2).withHour(18).withMinute(0), now.plusDays(2).withHour(21).withMinute(30), new BigDecimal("21350.00"), 200, 200),
                new Flight(null, "BA-249", "Ahmedabad (AMD)", "Paris (CDG)", now.plusDays(3).withHour(11).withMinute(10), now.plusDays(3).withHour(13).withMinute(30), new BigDecimal("48430.00"), 160, 160),
                new Flight(null, "LH-100", "Bengaluru (BLR)", "London (LHR)", now.plusDays(3).withHour(15).withMinute(0), now.plusDays(3).withHour(15).withMinute(50), new BigDecimal("29500.00"), 170, 170),
                new Flight(null, "EK-501", "Dubai (DXB)", "Mumbai (BOM)", now.plusDays(1).withHour(22).withMinute(0), now.plusDays(2).withHour(2).withMinute(30), new BigDecimal("12000.00"), 300, 300)
            );

            flightRepository.saveAll(sampleFlights);
            System.out.println("Sample flights seeded successfully!");
        } else {
            System.out.println("Flights database already contains data. Skipping seeding.");
        }
    }
}