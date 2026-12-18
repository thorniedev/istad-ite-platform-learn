#!/usr/bin/env bash
set -e

echo "1. Ensuring orders table exists with REPLICA IDENTITY FULL..."
docker exec -i ite-postgres psql -U iteuser -d order_db << 'SQL'
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE IF NOT EXISTS orders (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    customer_id UUID NOT NULL,
    business_id UUID NOT NULL,
    tracking_id UUID NOT NULL,
    price NUMERIC(10, 2) NOT NULL,
    order_status VARCHAR(50) NOT NULL,
    failure_messages TEXT,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

ALTER TABLE orders REPLICA IDENTITY FULL;
SQL

echo "2. Inserting 1,000,000 fake order records into PostgreSQL..."
docker exec -i ite-postgres psql -U iteuser -d order_db << 'SQL'
INSERT INTO orders (
    id,
    customer_id,
    business_id,
    tracking_id,
    price,
    order_status,
    failure_messages,
    version,
    created_at,
    updated_at
)
SELECT
    gen_random_uuid(),
    gen_random_uuid(),
    gen_random_uuid(),
    gen_random_uuid(),
    ROUND((RANDOM() * 490 + 10)::numeric, 2),
    (ARRAY['PENDING', 'PAID', 'APPROVED', 'CANCELLED'])[floor(random() * 4 + 1)],
    NULL,
    1,
    NOW() - (random() * interval '30 days'),
    NOW()
FROM generate_series(1, 1000000);

SELECT COUNT(*) AS total_pg_orders FROM orders;
SQL
