#!/usr/bin/env bash
set -e

ORDER_ID=$(python3 -c "import uuid; print(uuid.uuid4())")
echo "=========================================================="
echo " CDC Test: PostgreSQL -> Kafka -> Oracle Database"
echo " Order ID: $ORDER_ID"
echo "=========================================================="

echo "--> 1. Inserting order into PostgreSQL (order_db.orders)..."
docker exec ite-postgres psql -U iteuser -d order_db -c "
INSERT INTO orders (id, customer_id, business_id, tracking_id, price, order_status, failure_messages, version)
VALUES ('$ORDER_ID', gen_random_uuid(), gen_random_uuid(), gen_random_uuid(), 299.99, 'PENDING', NULL, 1);
"

echo "--> Waiting 2s for CDC replication to Oracle..."
sleep 2

echo "--> Checking Oracle (ite_user.orders):"
docker exec -i oracle-db sqlplus -s system/OraclePassword123@FREEPDB1 << EOF
SET LINESIZE 200;
SELECT ID, PRICE, ORDER_STATUS, VERSION FROM ite_user.orders WHERE id = '$ORDER_ID';
EXIT;
EOF

echo "--> 2. Updating order status to APPROVED and price to 350.00 in PostgreSQL..."
docker exec ite-postgres psql -U iteuser -d order_db -c "
UPDATE orders 
SET order_status = 'APPROVED', price = 350.00, version = 2, updated_at = NOW() 
WHERE id = '$ORDER_ID';
"

echo "--> Waiting 2s for CDC update replication to Oracle..."
sleep 2

echo "--> Checking Oracle after UPDATE:"
docker exec -i oracle-db sqlplus -s system/OraclePassword123@FREEPDB1 << EOF
SET LINESIZE 200;
SELECT ID, PRICE, ORDER_STATUS, VERSION FROM ite_user.orders WHERE id = '$ORDER_ID';
EXIT;
EOF

echo "--> 3. Deleting order from PostgreSQL..."
docker exec ite-postgres psql -U iteuser -d order_db -c "
DELETE FROM orders WHERE id = '$ORDER_ID';
"

echo "--> Waiting 2s for CDC delete replication to Oracle..."
sleep 2

echo "--> Checking Oracle after DELETE:"
docker exec -i oracle-db sqlplus -s system/OraclePassword123@FREEPDB1 << EOF
SET LINESIZE 200;
SELECT ID, PRICE, ORDER_STATUS, VERSION FROM ite_user.orders WHERE id = '$ORDER_ID';
EXIT;
EOF

echo "=========================================================="
echo " CDC Test Complete!"
echo "=========================================================="
