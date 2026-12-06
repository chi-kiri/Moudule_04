-- Chạy bằng psql với tài khoản quản trị PostgreSQL.
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'order_service') THEN
        CREATE ROLE order_service LOGIN PASSWORD 'order_pass';
    END IF;
END $$;

SELECT 'CREATE DATABASE order_db OWNER order_service'
WHERE NOT EXISTS (SELECT 1 FROM pg_database WHERE datname = 'order_db')
\gexec
