package com.backend.taskmanagementsystem.Controller;

import com.backend.taskmanagementsystem.entity.User;
import com.backend.taskmanagementsystem.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")

public class Usercontroller {

    @Autowired
    private UserService userservice;

    // ✅ Get user by ID (safe to keep)
    @GetMapping("/{id}")
    public User getUserById(@PathVariable Long id) {
        return userservice.getUserById(id);
    }

    // ✅ Update user by ID
    @PutMapping("/{id}")
    public User updateUser(@PathVariable Long id, @RequestBody User updatedUser) {
        updatedUser.setId(id);
        return userservice.updateUser(updatedUser);
    }

    // ✅ Delete user by ID
    @DeleteMapping("/{id}")
    public void deleteUser(@PathVariable Long id) {
        userservice.deleteUser(id);
    }
}
