INSERT INTO products (id, name, description, image_url)
SELECT 1, 'Tai nghe Bluetooth', 'Tai nghe không dây', '/images/headphones.jpg'
WHERE NOT EXISTS (SELECT 1 FROM products WHERE id = 1);
INSERT INTO products (id, name, description, image_url)
SELECT 2, 'Bàn phím cơ', 'Bàn phím có dây', '/images/keyboard.jpg'
WHERE NOT EXISTS (SELECT 1 FROM products WHERE id = 2);
