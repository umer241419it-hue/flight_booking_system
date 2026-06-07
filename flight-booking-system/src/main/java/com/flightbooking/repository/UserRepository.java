package com.flightbooking.repository;

import com.flightbooking.model.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.Optional;

/**
 * Repository for User documents
 */
public interface UserRepository extends MongoRepository<User, String> {
    // For logging in
    Optional<User> findByEmail(String email);
}

