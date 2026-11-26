package com.gadgethub;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class GadgetController {

    private final JdbcTemplate db;

    public GadgetController(JdbcTemplate db) {
        this.db = db;
    }

    /**
     * GET /api/gadgets?category=Phone&search=iphone
     * - category=All or missing → no category filter
     * - search → matches name OR brand OR description (case-insensitive)
     */
    @GetMapping("/gadgets")
    public List<Map<String, Object>> list(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String search) {

        StringBuilder sql = new StringBuilder("SELECT * FROM gadgets WHERE 1=1");
        List<Object> args = new ArrayList<>();

        if (category != null && !category.isBlank() && !category.equalsIgnoreCase("All")) {
            sql.append(" AND category = ?");
            args.add(category);
        }

        if (search != null && !search.isBlank()) {
            sql.append(" AND (LOWER(name) LIKE ? OR LOWER(brand) LIKE ? OR LOWER(description) LIKE ?)");
            String like = "%" + search.toLowerCase() + "%";
            args.add(like);
            args.add(like);
            args.add(like);
        }

        sql.append(" ORDER BY created_at DESC");
        return db.queryForList(sql.toString(), args.toArray());
    }

    @GetMapping("/gadgets/{id}")
    public Map<String, Object> get(@PathVariable Long id) {
        return db.queryForMap("SELECT * FROM gadgets WHERE id = ?", id);
    }

    // Only authenticated users reach here (AuthFilter enforces it)
    @PostMapping("/gadgets")
    public Map<String, Object> create(@RequestBody Map<String, Object> body) {
        db.update("""
            INSERT INTO gadgets (name, brand, category, price, stock, description, image_url)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """,
            body.get("name"), body.get("brand"), body.get("category"),
            body.get("price"), body.get("stock"),
            body.get("description"), body.get("image_url")
        );
        return Map.of("success", true);
    }

    @DeleteMapping("/gadgets/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        db.update("DELETE FROM gadgets WHERE id = ?", id);
        return Map.of("success", true);
    }

    @GetMapping("/categories")
    public List<String> categories() {
        return db.queryForList(
            "SELECT DISTINCT category FROM gadgets ORDER BY category", String.class);
    }
}
