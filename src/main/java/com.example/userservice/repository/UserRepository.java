package com.example.userservice.repository;

import com.example.userservice.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * JpaRepository provides:
 *
 *  - save()
 *  - findById()
 *  - findAll()
 *  - deleteById()
 *
 * No implementation required.
 * Spring generates proxy at runtime.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Example of derived query method.
     * Spring parses method name and builds query automatically.
     */
    boolean existsByEmail(String email);
}