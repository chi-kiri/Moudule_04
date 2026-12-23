INSERT INTO medicines (id, name, stock) VALUES
    (1, 'Paracetamol', 100),
    (2, 'Vitamin C', 50)
ON CONFLICT (id) DO NOTHING;
