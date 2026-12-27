CREATE TABLE IF NOT EXISTS products (
    id BIGINT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description VARCHAR(2000) NOT NULL,
    image_url VARCHAR(500) NOT NULL,
    price NUMERIC(12, 2) NOT NULL CHECK (price >= 0),
    promotion_price NUMERIC(12, 2) NOT NULL CHECK (promotion_price >= 0 AND promotion_price <= price)
);
