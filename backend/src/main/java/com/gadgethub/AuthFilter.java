package com.gadgethub;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Set;

@Component
public class AuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwt;

    // Public paths — anything not listed requires a valid token
    private static final Set<String> PUBLIC_POST = Set.of(
            "/api/auth/register", "/api/auth/login"
    );

    public AuthFilter(JwtUtil jwt) {
        this.jwt = jwt;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req,
                                    HttpServletResponse res,
                                    FilterChain chain) throws ServletException, IOException {

        String path = req.getRequestURI();
        String method = req.getMethod();

        // Allow public routes
        boolean isPublic =
                path.startsWith("/api/auth/") ||
                (method.equals("GET") && (
                        path.startsWith("/api/gadgets") ||
                        path.equals("/api/categories")
                ));

        if (isPublic) {
            chain.doFilter(req, res);
            return;
        }

        // Require Bearer token
        String header = req.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            res.setContentType("application/json");
            res.getWriter().write("{\"error\":\"Missing or invalid token\"}");
            return;
        }

        try {
            Claims claims = jwt.parse(header.substring(7));
            req.setAttribute("userEmail", claims.getSubject());
            req.setAttribute("userName", claims.get("name"));
            chain.doFilter(req, res);
        } catch (Exception e) {
            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            res.setContentType("application/json");
            res.getWriter().write("{\"error\":\"Invalid or expired token\"}");
        }
    }
}
