CREATE TABLE IF NOT EXISTS orders (
    id VARCHAR(36) PRIMARY KEY,
    product_id BIGINT NOT NULL,
    quantity INTEGER NOT NULL CHECK (quantity > 0),
    email VARCHAR(255) NOT NULL,
    event_status VARCHAR(20) NOT NULL
);
