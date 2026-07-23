#!/bin/bash

for i in $(seq 1 10000)
do
    echo "Creating product $i..."

    PRODUCT_RESPONSE=$(curl -s -X POST http://localhost:8081/products/create \
      -H "Content-Type: application/json" \
      -d "{
        \"productName\": \"Test Product $i\",
        \"price\": 999.99
      }")

    echo "Product Response:"
    echo "$PRODUCT_RESPONSE"

    PRODUCT_ID=$(echo "$PRODUCT_RESPONSE" | jq -r '.productId')

    echo "Product ID: $PRODUCT_ID"

    echo "Creating inventory..."

    curl -s -X POST http://localhost:8082/inventory \
      -H "Content-Type: application/json" \
      -d "{
        \"productId\": \"$PRODUCT_ID\",
        \"quantity\": 1000
      }"

    echo
    echo "-----------------------------------"

    if (( i % 100 == 0 )); then
        echo "Created $i products"
    fi
done

echo "Done!"