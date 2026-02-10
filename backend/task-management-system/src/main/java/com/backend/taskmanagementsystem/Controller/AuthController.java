package com.backend.taskmanagementsystem.Controller;

import com.backend.taskmanagementsystem.entity.User;
import com.backend.taskmanagementsystem.service.UserService;
import com.backend.taskmanagementsystem.security.JwtUtil;
import com.backend.taskmanagementsystem.service.CustomUserDetailsService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/auth")

public class AuthController {

    private final UserService               userService;
    private final BCryptPasswordEncoder     passwordEncoder;
    private final AuthenticationManager     authenticationManager;
    private final CustomUserDetailsService  userDetailsService;
    private final JwtUtil                   jwtUtil;

    public AuthController(UserService userService,
                          BCryptPasswordEncoder passwordEncoder,
                          AuthenticationManager authenticationManager,
                          CustomUserDetailsService userDetailsService,
                          JwtUtil jwtUtil) {
        this.userService           = userService;
        this.passwordEncoder       = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.userDetailsService    = userDetailsService;
        this.jwtUtil               = jwtUtil;
    }

    /** Register new user */
    @PostMapping("/register")
    public ResponseEntity<User> register(@RequestBody User user) {
        // Remove password encoding here to avoid double encoding
        User saved = userService.registerUser(user);
        saved.setPassword(null);
        return ResponseEntity.ok(saved);
    }

    /** Authenticate and return JWT */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest req) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword())
        );
        UserDetails details = userDetailsService.loadUserByUsername(req.getEmail());
        String token = jwtUtil.generateToken(details.getUsername());
        return ResponseEntity.ok(new AuthResponse(token));
    }

    /** Get current user */
    @GetMapping("/me")
    public ResponseEntity<User> me(Principal principal) {
        if (principal == null) {
            return ResponseEntity.status(401).build();
        }
        User user = userService.getUserByEmail(principal.getName());
        user.setPassword(null);
        return ResponseEntity.ok(user);
    }

    // --- DTOs ---

    public static class AuthRequest {
        private String email;
        private String password;
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }

    public static class AuthResponse {
        private final String token;
        public AuthResponse(String token) { this.token = token; }
        public String getToken() { return token; }
    }
}
