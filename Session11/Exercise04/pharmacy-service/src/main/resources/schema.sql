CREATE TABLE IF NOT EXISTS medicines (
    id BIGINT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    quantity INTEGER NOT NULL CHECK (quantity >= 0)
);
