#!/usr/bin/env bash
# Checks balancing, removal and addition of replicas. Needs: mvn package and docker compose up -d
set -e
client() { java -cp catalog-client/target/classes software.ulpgc.kata5.client.Main http://localhost:8080 6; }

echo "### 1. Initial balancing"; client

docker compose stop catalog-v1-1; sleep 8
echo "### 2. After stopping catalog-v1-1"; client

docker compose --profile extra up -d catalog-v1-3; sleep 10
echo "### 3. After adding catalog-v1-3"; client
