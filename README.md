# GadgetHub 🛒

A modern gadget-selling web application with user authentication and live search — built with **Spring Boot**, **PostgreSQL**, and a clean **Nginx-served frontend**.

![Stack](https://img.shields.io/badge/Java-17-orange) ![Stack](https://img.shields.io/badge/Spring%20Boot-3.2.5-green) ![Stack](https://img.shields.io/badge/PostgreSQL-16-blue) ![Stack](https://img.shields.io/badge/Docker-Compose-2496ED)

---

## 📋 Overview

GadgetHub is a full-stack demo store for selling premium gadgets. It includes:

- 🛍️ **Product catalog** with images, brand, category, price, and stock
- 🔍 **Live search** — filters by name, brand, or description as you type (debounced)
- 🏷️ **Category filter** — Phone, Laptop, Tablet, Audio, Wearable
- 🔐 **User authentication** — register/login with JWT + BCrypt password hashing
- 🛒 **Shopping cart** — slide-out drawer with quantity controls
- ➕ **Admin panel** — add new products (requires login)
- 📱 **Responsive design** — works on desktop and mobile

---

## 🧱 Tech Stack

| Layer | Technology |
|---|---|
| **Frontend** | HTML5, CSS3, Vanilla JavaScript (served by Nginx) |
| **Backend** | Java 17, Spring Boot 3.2.5, Spring JDBC, JJWT 0.12.5 |
| **Database** | PostgreSQL 16 |
| **Container** | Docker & Docker Compose |
| **Web Server** | Nginx (reverse proxy + static hosting) |

---
## 📁 Project Structure
gadgethub/
├── README.md
├── .gitignore
├── docker-compose.yml
│
├── db/
│ └── init.sql # Schema + seed data
│
├── backend/
│ ├── Dockerfile # Multi-stage build (Maven → JRE)
│ ├── pom.xml
│ └── src/main/
│ ├── java/com/gadgethub/
│ │ ├── App.java # Spring Boot entry point
│ │ ├── JwtUtil.java # JWT generation & validation
│ │ ├── AuthFilter.java # Bearer token filter
│ │ ├── AuthController.java # /api/auth/register & /login
│ │ └── GadgetController.java # /api/gadgets & /api/categories
│ └── resources/
│ ├── application.properties
│ └── schema.sql # Auto-applied on boot
│
└── frontend/
├── Dockerfile
├── nginx.conf
└── index.html # Single-page store UI
