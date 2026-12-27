CREATE TABLE IF NOT EXISTS medicine_stock (
    name VARCHAR(255) PRIMARY KEY,
    quantity BIGINT NOT NULL CHECK (quantity >= 0)
);
