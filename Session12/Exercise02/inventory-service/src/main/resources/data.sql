INSERT INTO inventory_stock (product_id, quantity)
SELECT 1, 100 WHERE NOT EXISTS (SELECT 1 FROM inventory_stock WHERE product_id = 1);
INSERT INTO inventory_stock (product_id, quantity)
SELECT 2, 50 WHERE NOT EXISTS (SELECT 1 FROM inventory_stock WHERE product_id = 2);
