package com.example.userservice.entity;

import jakarta.persistence.*;

/**
 * Represents the USERS table in database.
 *
 * Important:
 *  - This class MUST NOT contain business logic.
 *  - It only represents persistence structure.
 */
@Entity
@Table(name = "users") // Explicit table name is a good practice
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Name of the user.
     * We will enforce validation at DTO level, not entity level.
     */
    private String name;

    /**
     * Email of user.
     * In real systems:
     *   - Unique constraint should be added.
     */
    private String email;

    // ====== Getters and Setters ======

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}