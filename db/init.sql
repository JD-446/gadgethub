-- Users
CREATE TABLE IF NOT EXISTS users (
    id SERIAL PRIMARY KEY,
    email VARCHAR(150) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    name VARCHAR(120) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Gadgets (unchanged)
CREATE TABLE IF NOT EXISTS gadgets (
    id SERIAL PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    brand VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    price NUMERIC(10,2) NOT NULL,
    stock INTEGER NOT NULL DEFAULT 0,
    description TEXT,
    image_url TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Seed gadgets
INSERT INTO gadgets (name, brand, category, price, stock, description, image_url) VALUES
('iPhone 15 Pro', 'Apple', 'Phone', 999.00, 25, 'Titanium body, A17 Pro chip, 48MP camera.', 'https://images.unsplash.com/photo-1592750475338-74b7b21085ab?w=500'),
('Galaxy S24 Ultra', 'Samsung', 'Phone', 1199.00, 18, '200MP camera, S Pen, Snapdragon 8 Gen 3.', 'https://images.unsplash.com/photo-1610945265064-0e34e5519bbf?w=500'),
('MacBook Pro 14"', 'Apple', 'Laptop', 1999.00, 10, 'M3 Pro chip, 18GB RAM, Liquid Retina XDR.', 'https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=500'),
('Sony WH-1000XM5', 'Sony', 'Audio', 399.00, 40, 'Industry-leading noise canceling headphones.', 'https://images.unsplash.com/photo-1583394838336-acd977736f90?w=500'),
('iPad Air', 'Apple', 'Tablet', 599.00, 22, 'M2 chip, 11-inch Liquid Retina display.', 'https://images.unsplash.com/photo-1544244015-0df4b3ffc6b0?w=500'),
('Apple Watch Series 9', 'Apple', 'Wearable', 429.00, 30, 'Always-on display, heart rate, GPS.', 'https://images.unsplash.com/photo-1434493789847-2f02dc6ca35d?w=500'),
('Dell XPS 15', 'Dell', 'Laptop', 1799.00, 8, 'Intel i9, RTX 4060, 32GB RAM, 4K OLED.', 'https://images.unsplash.com/photo-1593642632823-8f785ba67e45?w=500'),
('AirPods Pro 2', 'Apple', 'Audio', 249.00, 50, 'Active noise cancellation, adaptive audio.', 'https://images.unsplash.com/photo-1606841837239-c5a1a4a07af7?w=500')
ON CONFLICT DO NOTHING;

-- Demo user (password: demo1234 — BCrypt hash pre-computed)
INSERT INTO users (email, password_hash, name) VALUES
('demo@gadgethub.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Demo User')
ON CONFLICT (email) DO NOTHING;
