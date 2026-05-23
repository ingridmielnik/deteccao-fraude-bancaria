#!/usr/bin/env bash
set -euo pipefail

BASE_URL="${1:-http://localhost:8081}"

echo "=== FinGuard AI — Seeding Synthetic Transactions ==="

transactions=(
  '{"customerId":"CUST-001","amount":150.00,"currency":"USD","merchantName":"Amazon","country":"BR","deviceId":"DEV-MOBILE-01","customerIp":"192.168.1.10","type":"PURCHASE"}'
  '{"customerId":"CUST-001","amount":25.99,"currency":"USD","merchantName":"Netflix","country":"BR","deviceId":"DEV-MOBILE-01","customerIp":"192.168.1.10","type":"PAYMENT"}'
  '{"customerId":"CUST-002","amount":3200.00,"currency":"USD","merchantName":"Apple Store","country":"US","deviceId":"DEV-DESKTOP-01","customerIp":"10.0.0.5","type":"PURCHASE"}'
  '{"customerId":"CUST-003","amount":15000.00,"currency":"USD","merchantName":"Wire Transfer","country":"KP","deviceId":"DEV-UNKNOWN-99","customerIp":"203.0.113.42","type":"TRANSFER"}'
  '{"customerId":"CUST-002","amount":50.00,"currency":"USD","merchantName":"Uber","country":"US","deviceId":"DEV-MOBILE-02","customerIp":"10.0.0.5","type":"PAYMENT"}'
  '{"customerId":"CUST-004","amount":28000.00,"currency":"USD","merchantName":"Luxury Store","country":"RU","deviceId":"DEV-UNKNOWN-99","customerIp":"198.51.100.7","type":"PURCHASE"}'
  '{"customerId":"CUST-001","amount":9.99,"currency":"USD","merchantName":"Spotify","country":"BR","deviceId":"DEV-MOBILE-01","customerIp":"192.168.1.10","type":"PAYMENT"}'
  '{"customerId":"CUST-005","amount":42000.00,"currency":"USD","merchantName":"Offshore Corp","country":"NG","deviceId":"DEV-UNKNOWN-99","customerIp":"203.0.113.99","type":"TRANSFER"}'
  '{"customerId":"CUST-003","amount":89.90,"currency":"USD","merchantName":"Steam","country":"PT","deviceId":"DEV-DESKTOP-01","customerIp":"192.168.2.20","type":"PURCHASE"}'
  '{"customerId":"CUST-002","amount":7500.00,"currency":"USD","merchantName":"Electronics Import","country":"IR","deviceId":"DEV-TABLET-01","customerIp":"10.0.0.5","type":"PURCHASE"}'
)

for i in "${!transactions[@]}"; do
  echo ""
  echo "--- Transaction $((i+1))/${#transactions[@]} ---"
  curl -s -X POST "${BASE_URL}/transactions" \
    -H "Content-Type: application/json" \
    -d "${transactions[$i]}" | python3 -m json.tool 2>/dev/null || \
  curl -s -X POST "${BASE_URL}/transactions" \
    -H "Content-Type: application/json" \
    -d "${transactions[$i]}"
  echo ""
  sleep 1
done

echo ""
echo "=== Seeding complete. Check fraud analysis at http://localhost:8082/fraud-analysis/high-risk ==="
