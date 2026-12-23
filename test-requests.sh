#!/usr/bin/env bash
set -e

BASE_URL=${BASE_URL:-http://localhost:8080/couriers}
COURIER=${1:-courier-1}

send() {
  curl -s -o /dev/null -w "%{http_code}\n" -X POST "$BASE_URL/locations" \
    -H "Content-Type: application/json" \
    -d "{\"courierId\":\"$COURIER\",\"lat\":$1,\"lng\":$2,\"time\":\"$3\"}"
}

echo "Sending locations for $COURIER..."
send 40.9923307 29.1244229 "2024-01-01T10:00:00Z"
send 40.9923500 29.1244500 "2024-01-01T10:00:30Z"
send 40.9890000 29.1200000 "2024-01-01T10:03:00Z"
send 40.9861060 29.1161293 "2024-01-01T10:06:00Z"

echo
echo "Total distance:"
curl -s "$BASE_URL/$COURIER/total-distance"
echo
echo
echo "Store entrances:"
curl -s "$BASE_URL/$COURIER/store-entrances"
echo
