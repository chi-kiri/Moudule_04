INSERT INTO products (id, name, description, image_url, price, promotion_price)
SELECT 1, 'Tai nghe Bluetooth', 'Tai nghe không dây', '/images/headphones.jpg', 500000.00, 450000.00
WHERE NOT EXISTS (SELECT 1 FROM products WHERE id = 1);
INSERT INTO products (id, name, description, image_url, price, promotion_price)
SELECT 2, 'Bàn phím cơ', 'Bàn phím có dây', '/images/keyboard.jpg', 800000.00, 700000.00
WHERE NOT EXISTS (SELECT 1 FROM products WHERE id = 2);
