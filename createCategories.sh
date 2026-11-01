#!/usr/bin/env bash

fileLocation='categories.txt'



while IFS= read -r line; do
    payload=$(echo "$line" | awk -F '|' '{printf "{\"name\": \"%s\",\"description\": \"%s\"}", $1, $2}')

    curl -X POST 'http://localhost:8080/v1/inventory/categories' -H 'Content-Type: application/json' \
    --data "$payload" -i
    echo ""
done < $fileLocation
