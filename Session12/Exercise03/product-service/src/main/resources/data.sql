INSERT INTO products (id, name, quantity)
SELECT 1, 'Tai nghe Bluetooth', 1 WHERE NOT EXISTS (SELECT 1 FROM products WHERE id = 1);
INSERT INTO products (id, name, quantity)
SELECT 2, 'Bàn phím cơ', 10 WHERE NOT EXISTS (SELECT 1 FROM products WHERE id = 2);
