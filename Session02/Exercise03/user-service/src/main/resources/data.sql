INSERT INTO users (id, username, email)
VALUES (1, 'hung', 'hung@example.com')
ON CONFLICT (id) DO NOTHING;
