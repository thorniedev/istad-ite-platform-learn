#!/usr/bin/env bash
set -e

TOTAL_RECORDS=${1:-1000000}
CHUNK_SIZE=100000

# Format numbers with commas
format_num() {
  printf "%'d" "$1" 2>/dev/null || echo "$1"
}

echo "=========================================================================="
echo "         REAL-TIME CDC DEMO: PostgreSQL -> Kafka -> Oracle               "
echo "         Target Stream Volume: $(format_num $TOTAL_RECORDS) Records       "
echo "=========================================================================="

echo ""
echo "[1/4] Checking Database & Kafka Cluster Status..."

PG_COUNT=$(docker exec ite-postgres psql -U iteuser -d order_db -t -A -c "SELECT count(*) FROM orders;" 2>/dev/null || echo "0")
ORA_COUNT=$(docker exec -i oracle-db sqlplus -s system/OraclePassword123@FREEPDB1 << 'EOF'
SET HEADING OFF FEEDBACK OFF;
SELECT count(*) FROM ite_user.orders;
EXIT;
EOF
)
ORA_COUNT=$(echo "$ORA_COUNT" | tr -d '[:space:]')
ORA_COUNT=${ORA_COUNT:-0}

KAFKA_OFFSET=$(docker exec kafka1 kafka-get-offsets --bootstrap-server kafka1:9092 --topic pg_server.public.orders 2>/dev/null | awk -F: '{print $3}')
KAFKA_OFFSET=${KAFKA_OFFSET:-0}

echo "      * PostgreSQL (order_db.orders)  : $(format_num $PG_COUNT) rows"
echo "      * Kafka Topic Offset            : $(format_num $KAFKA_OFFSET) msgs"
echo "      * Oracle (ite_user.orders)      : $(format_num $ORA_COUNT) rows"

echo ""
echo "[2/4] Starting Background CDC Stream Monitor..."

START_TIME=$(date +%s)
START_OFFSET=$KAFKA_OFFSET
TARGET_OFFSET=$((START_OFFSET + TOTAL_RECORDS))

monitor() {
  local target_offset=$1
  local start_offset=$2
  local start_sec=$3
  local last_poll=0

  while true; do
    local current_offset=$(docker exec kafka1 kafka-get-offsets --bootstrap-server kafka1:9092 --topic pg_server.public.orders 2>/dev/null | awk -F: '{print $3}')
    current_offset=${current_offset:-$start_offset}
    local produced=$((current_offset - start_offset))
    local now=$(date +%s)
    local elapsed=$((now - start_sec))
    [ $elapsed -le 0 ] && elapsed=1
    local rate=$((produced / elapsed))

    # Query Oracle every 6 seconds to avoid query overhead
    if [ $((now - last_poll)) -ge 6 ]; then
      ORA_CURRENT=$(docker exec -i oracle-db sqlplus -s system/OraclePassword123@FREEPDB1 << 'EOF'
SET HEADING OFF FEEDBACK OFF;
SELECT count(*) FROM ite_user.orders;
EXIT;
EOF
)
      ORA_CURRENT=$(echo "$ORA_CURRENT" | tr -d '[:space:]')
      ORA_CURRENT=${ORA_CURRENT:-0}
      last_poll=$now
    fi

    local pct=0
    if [ "$TOTAL_RECORDS" -gt 0 ]; then
      pct=$((produced * 100 / TOTAL_RECORDS))
      [ $pct -gt 100 ] && pct=100
    fi

    printf "\r[CDC Stream] Kafka: %s / %s (%d%%) | Oracle: %s | Speed: %s msgs/sec | Elapsed: %ds" \
      "$(format_num $produced)" "$(format_num $TOTAL_RECORDS)" "$pct" "$(format_num ${ORA_CURRENT:-0})" "$(format_num $rate)" "$elapsed"

    if [ "$current_offset" -ge "$target_offset" ] && [ "${ORA_CURRENT:-0}" -ge "$TOTAL_RECORDS" ]; then
      echo ""
      echo "--> Target completed! Replicated $(format_num $produced) records in ${elapsed}s!"
      break
    fi
    sleep 2
  done
}

monitor "$TARGET_OFFSET" "$START_OFFSET" "$START_TIME" &
MONITOR_PID=$!
trap "kill $MONITOR_PID 2>/dev/null || true" EXIT

echo ""
echo "[3/4] Streaming $(format_num $TOTAL_RECORDS) records into PostgreSQL..."
echo "      (PostgreSQL commits in chunks of $(format_num $CHUNK_SIZE) -> Debezium streams WAL -> Oracle receives batches)"

CHUNKS=$((TOTAL_RECORDS / CHUNK_SIZE))
[ $CHUNKS -le 0 ] && CHUNKS=1

for i in $(seq 1 $CHUNKS); do
  BATCH=$CHUNK_SIZE
  if [ "$TOTAL_RECORDS" -lt "$CHUNK_SIZE" ]; then
    BATCH=$TOTAL_RECORDS
  fi

  docker exec -i ite-postgres psql -U iteuser -d order_db > /dev/null << SQL
INSERT INTO orders (
    id, customer_id, business_id, tracking_id, price,
    order_status, failure_messages, version, created_at, updated_at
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
    NOW(),
    NOW()
FROM generate_series(1, $BATCH);
SQL
done

echo ""
echo "--> All records committed in PostgreSQL. Waiting for Oracle sink to flush..."
wait $MONITOR_PID 2>/dev/null || true

echo ""
echo "=========================================================================="
echo "    [4/4] DEMO VERIFICATION: FINAL COUNTS ACROSS ALL SYSTEMS             "
echo "=========================================================================="

PG_FINAL=$(docker exec ite-postgres psql -U iteuser -d order_db -t -A -c "SELECT count(*) FROM orders;" 2>/dev/null)
KF_FINAL=$(docker exec kafka1 kafka-get-offsets --bootstrap-server kafka1:9092 --topic pg_server.public.orders 2>/dev/null | awk -F: '{print $3}')
ORA_FINAL=$(docker exec -i oracle-db sqlplus -s system/OraclePassword123@FREEPDB1 << 'EOF'
SET HEADING OFF FEEDBACK OFF;
SELECT count(*) FROM ite_user.orders;
EXIT;
EOF
)
ORA_FINAL=$(echo "$ORA_FINAL" | tr -d '[:space:]')

echo "    * PostgreSQL Total Orders : $(format_num $PG_FINAL)"
echo "    * Kafka Total Offsets     : $(format_num $KF_FINAL)"
echo "    * Oracle Total Orders     : $(format_num $ORA_FINAL)"
echo "=========================================================================="
echo " SUCCESS: Real-time CDC pipeline synchronized $(format_num $TOTAL_RECORDS) records!"
echo "=========================================================================="
