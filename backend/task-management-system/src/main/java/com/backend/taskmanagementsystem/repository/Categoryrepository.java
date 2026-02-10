package com.backend.taskmanagementsystem.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.backend.taskmanagementsystem.entity.Category;

public interface Categoryrepository extends JpaRepository<Category, Long> {
    Category findByName(String name);
}

