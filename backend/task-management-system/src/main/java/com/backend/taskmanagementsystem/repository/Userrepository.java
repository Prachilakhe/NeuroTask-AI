package com.backend.taskmanagementsystem.repository;

import com.backend.taskmanagementsystem.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface Userrepository extends JpaRepository<User, Long> {

    // ✅ For login and validation by email
    Optional<User> findByEmail(String email);

    // ✅ For checking duplicate emails during signup
    boolean existsByEmail(String email);

    // Optional: if you need to fetch by username too
    Optional<User> findByUsername(String username);
}
