#!/usr/bin/env bash
set -e

CONNECT_URL=${CONNECT_URL:-"http://localhost:8083"}
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

echo "===> Checking Kafka Connect availability at $CONNECT_URL..."
until curl -s -f "$CONNECT_URL/" > /dev/null; do
  echo "Kafka Connect is not ready yet. Waiting 5s..."
  sleep 5
done

echo "===> Registering postgres-orders-source connector..."
curl -s -X PUT -H "Content-Type: application/json" \
  --data @"$SCRIPT_DIR/postgres-orders-source.json" \
  "$CONNECT_URL/connectors/postgres-orders-source/config" | jq .

echo "===> Registering oracle-orders-sink connector..."
curl -s -X PUT -H "Content-Type: application/json" \
  --data @"$SCRIPT_DIR/oracle-orders-sink.json" \
  "$CONNECT_URL/connectors/oracle-orders-sink/config" | jq .

echo "===> Connector statuses:"
curl -s "$CONNECT_URL/connectors?expand=status" | jq .
