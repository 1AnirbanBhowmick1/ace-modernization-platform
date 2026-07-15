#!/bin/sh

echo "Waiting for Kafka..."

sleep 10

echo "Creating topic: seatmap.requested"

/opt/kafka/bin/kafka-topics.sh \
  --create \
  --if-not-exists \
  --topic seatmap.requested \
  --bootstrap-server kafka:9092 \
  --partitions 1 \
  --replication-factor 1

echo "Kafka topics ready."

tail -f /dev/null
