INSERT INTO products (id, name, stock_quantity)
VALUES (1, 'Laptop', 10)
ON CONFLICT (id) DO NOTHING;
