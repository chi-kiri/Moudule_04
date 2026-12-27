INSERT INTO medicine_stock (name, quantity)
SELECT 'Panadol', 0 WHERE NOT EXISTS (SELECT 1 FROM medicine_stock WHERE name = 'Panadol');
