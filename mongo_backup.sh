#!/bin/bash
set -euo pipefail
echo "starting the backup for the mongo db"
mkdir -p /tmp/backup
FILE=mongo-$(date +%F-%H%M).gz
docker exec home-inventory-mongodb-1 sh -c 'mongodump -u "$MONGO_INITDB_ROOT_USERNAME" -p "$MONGO_INITDB_ROOT_PASSWORD" --authenticationDatabase admin --archive --gzip' > "/tmp/$FILE"
cp "/tmp/$FILE" /tmp/backup/
echo "completed the backup for mongodb and stored file $FILE to S3 bucket"
rm -f "/tmp/$FILE"
