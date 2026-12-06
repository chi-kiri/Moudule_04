-- Chạy bằng psql với tài khoản quản trị PostgreSQL.
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'user_service') THEN
        CREATE ROLE user_service LOGIN PASSWORD 'user_pass';
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'inventory_service') THEN
        CREATE ROLE inventory_service LOGIN PASSWORD 'inventory_pass';
    END IF;
END $$;

SELECT 'CREATE DATABASE user_db OWNER user_service'
WHERE NOT EXISTS (SELECT 1 FROM pg_database WHERE datname = 'user_db')
\gexec
SELECT 'CREATE DATABASE inventory_db OWNER inventory_service'
WHERE NOT EXISTS (SELECT 1 FROM pg_database WHERE datname = 'inventory_db')
\gexec
