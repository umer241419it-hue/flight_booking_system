package com.flightbooking.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import java.util.Set;

@Data // Lombok annotation to create getters, setters, toString, etc.
@Document(collection = "users") // Tells Spring this is a MongoDB document
public class User {

    @Id
    private String id;

    @Indexed(unique = true) // Ensures no two users have the same email
    private String email;

    private String password; // In a real app, this will be hashed!
    
    private String fullName;

    private Set<String> roles; // For security (e.g., "ROLE_USER", "ROLE_ADMIN")
}