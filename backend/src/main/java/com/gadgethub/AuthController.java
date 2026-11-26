package com.gadgethub;

import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final JdbcTemplate db;
    private final JwtUtil jwt;
    private final BCryptPasswordEncoder bcrypt = new BCryptPasswordEncoder();

    public AuthController(JdbcTemplate db, JwtUtil jwt) {
        this.db = db;
        this.jwt = jwt;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        String password = body.get("password");
        String name = body.get("name");

        if (email == null || password == null || name == null
                || email.isBlank() || password.length() < 6 || name.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Name, email, and password (min 6 chars) are required"));
        }

        Integer exists = db.queryForObject(
                "SELECT COUNT(*) FROM users WHERE email = ?", Integer.class, email);
        if (exists != null && exists > 0) {
            return ResponseEntity.status(409)
                    .body(Map.of("error", "Email already registered"));
        }

        db.update("INSERT INTO users (email, password_hash, name) VALUES (?, ?, ?)",
                email, bcrypt.encode(password), name);

        String token = jwt.generate(email, name);
        return ResponseEntity.ok(Map.of(
                "token", token,
                "user", Map.of("email", email, "name", name)
        ));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        String password = body.get("password");

        if (email == null || password == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Email and password required"));
        }

        var rows = db.queryForList(
                "SELECT email, password_hash, name FROM users WHERE email = ?", email);
        if (rows.isEmpty()) {
            return ResponseEntity.status(401).body(Map.of("error", "Invalid credentials"));
        }

        Map<String, Object> user = rows.get(0);
        String hash = (String) user.get("password_hash");
        if (!bcrypt.matches(password, hash)) {
            return ResponseEntity.status(401).body(Map.of("error", "Invalid credentials"));
        }

        String name = (String) user.get("name");
        String token = jwt.generate(email, name);
        return ResponseEntity.ok(Map.of(
                "token", token,
                "user", Map.of("email", email, "name", name)
        ));
    }
}
