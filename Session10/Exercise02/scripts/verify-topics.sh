#!/usr/bin/env bash
set -euo pipefail

bootstrap="${BOOTSTRAP_SERVER:-kafka:29092}"
topics_bin="${KAFKA_TOPICS_BIN:-/opt/kafka/bin/kafka-topics.sh}"

"$topics_bin" --bootstrap-server "$bootstrap" --list

verify_topic() {
    local topic="$1" expected="$2" description actual
    description=$("$topics_bin" --bootstrap-server "$bootstrap" --describe --topic "$topic")
    printf '%s\n' "$description"
    actual=$(printf '%s\n' "$description" | awk '{
        for (i = 1; i <= NF; i++)
            if ($i == "PartitionCount:") print $(i + 1)
    }')
    if [[ "$actual" != "$expected" ]]; then
        printf 'ERROR: %s needs %s partitions, got %s\n' "$topic" "$expected" "$actual" >&2
        return 1
    fi
}

verify_topic medicine-stock-events 3
verify_topic medicine-price-updates 1
verify_topic pharmacy-notifications 2
printf 'OK: All three topics have the required partition counts (3, 1, 2).\n'
