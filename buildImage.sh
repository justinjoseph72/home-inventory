#!/usr/bin/env bash
HASH=$(git rev-parse --short HEAD)
docker build --build-arg COMMIT_HASH=$HASH -t home-inventory:$HASH -t home-inventory:latest .