#!/usr/bin/env bash
set -euo pipefail

bootstrap="${BOOTSTRAP_SERVER:-kafka:29092}"
topics_bin="${KAFKA_TOPICS_BIN:-/opt/kafka/bin/kafka-topics.sh}"

create_topic() {
    "$topics_bin" --bootstrap-server "$bootstrap" --create --if-not-exists \
        --topic "$1" --partitions "$2" --replication-factor 1
}

create_topic medicine-stock-events 3
create_topic medicine-price-updates 1
create_topic pharmacy-notifications 2

# Kiểm tra cả Topic đã có sẵn để phát hiện sai số Partition.
exec bash "$(dirname "${BASH_SOURCE[0]}")/verify-topics.sh"
