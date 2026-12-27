INSERT INTO medicines (id, name, unit, price)
SELECT 1, 'Paracetamol 500mg', 'Viên', 2000.00
WHERE NOT EXISTS (SELECT 1 FROM medicines WHERE id = 1);
INSERT INTO medicines (id, name, unit, price)
SELECT 2, 'Vitamin C 500mg', 'Viên', 1500.00
WHERE NOT EXISTS (SELECT 1 FROM medicines WHERE id = 2);
