INSERT INTO medicines (id, name, quantity)
SELECT 1, 'Panadol', 1 WHERE NOT EXISTS (SELECT 1 FROM medicines WHERE id = 1);
