#!/usr/bin/env bash

set -euo pipefail

# ============================================================
# Usage:
#
# export PGDATABASE=postgres
# export PGUSER=postgres
# export PGHOST=localhost
# export PGPORT=5432
#
# ./postgres_benchmark.sh
# ============================================================

#configuration matching Java benchmarks
DB="${PGDATABASE:-postgres}"
NUM_RECORDS=2000
TX_PER_THREAD=50
INSERTS_PER_TX=10
THREAD_COUNTS=(1 4 8)

#dependency checks
for cmd in psql pgbench awk sort sed wc mktemp; do
  if ! command -v "$cmd" >/dev/null 2>&1; then
    echo "ERROR: '$cmd' is not installed or not in PATH."
    exit 1
  fi
done

#temporary directory setup
TMPDIR_BENCH="$(mktemp -d)"

cleanup() {
  rm -rf "$TMPDIR_BENCH"
}

trap cleanup EXIT

READ_SQL="$TMPDIR_BENCH/read.sql"
THROUGHPUT_SQL="$TMPDIR_BENCH/throughput.sql"

#generate pgbench SQL scripts
cat >"$READ_SQL" <<'SQL'
\set id random(0, 1999)
SELECT id FROM latency_table WHERE id = :id;
SQL

cat >"$THROUGHPUT_SQL" <<'SQL'
BEGIN;

INSERT INTO bench_table(payload) VALUES ('row0');
INSERT INTO bench_table(payload) VALUES ('row1');
INSERT INTO bench_table(payload) VALUES ('row2');
INSERT INTO bench_table(payload) VALUES ('row3');
INSERT INTO bench_table(payload) VALUES ('row4');
INSERT INTO bench_table(payload) VALUES ('row5');
INSERT INTO bench_table(payload) VALUES ('row6');
INSERT INTO bench_table(payload) VALUES ('row7');
INSERT INTO bench_table(payload) VALUES ('row8');
INSERT INTO bench_table(payload) VALUES ('row9');

COMMIT;
SQL

#print latency statistics (avg, p95, p99) from pgbench logs
print_latency_stats() {
  local label="$1"
  local prefix="$2"

  local values="$TMPDIR_BENCH/latencies.txt"
  local sorted="$TMPDIR_BENCH/latencies_sorted.txt"

  : >"$values"

  for f in "${prefix}".*; do
    if [ -f "$f" ]; then
      awk '$3 ~ /^[0-9]+$/ { print $3 }' "$f" >>"$values"
    fi
  done

  if [ ! -s "$values" ]; then
    echo "ERROR: No pgbench latency records found."
    exit 1
  fi

  sort -n "$values" >"$sorted"

  local n
  n="$(wc -l <"$sorted" | tr -d ' ')"

  local p95_index
  local p99_index

  p95_index="$(((n * 95 + 99) / 100))"
  p99_index="$(((n * 99 + 99) / 100))"

  if [ "$p95_index" -lt 1 ]; then
    p95_index=1
  fi

  if [ "$p99_index" -lt 1 ]; then
    p99_index=1
  fi

  local avg
  local p95
  local p99

  avg="$(
    awk '
        {
            total += $1
        }
        END {
            if (NR > 0)
                printf "%.2f", total / NR
            else
                printf "0.00"
        }
        ' "$values"
  )"

  p95="$(sed -n "${p95_index}p" "$sorted")"
  p99="$(sed -n "${p99_index}p" "$sorted")"

  printf "%s: avg=%.2fµs  p95=%.2fµs  p99=%.2fµs  n=%d\n" \
    "$label" \
    "$avg" \
    "$p95" \
    "$p99" \
    "$n"
}

run_read_benchmark() {
  echo
  echo "========================================"
  echo "READ LATENCY BENCHMARK"
  echo "========================================"

  psql -d "$DB" -v ON_ERROR_STOP=1 >/dev/null <<SQL
DROP TABLE IF EXISTS latency_table;

CREATE TABLE latency_table (
    id integer PRIMARY KEY,
    payload varchar(20)
);

INSERT INTO latency_table(id, payload)
SELECT i, 'row' || i
FROM generate_series(0, $((NUM_RECORDS - 1))) AS g(i);

ANALYZE latency_table;

CHECKPOINT;
SQL

  local read_prefix="$TMPDIR_BENCH/read"

  pgbench \
    -n \
    -c 1 \
    -j 1 \
    -t "$NUM_RECORDS" \
    -M prepared \
    -f "$READ_SQL" \
    -l \
    --log-prefix="$read_prefix" \
    "$DB" \
    >/dev/null

  print_latency_stats \
    "READ LATENCY" \
    "$read_prefix"
}

run_throughput_benchmark() {
  echo
  echo "========================================"
  echo "THROUGHPUT BENCHMARK"
  echo "========================================"

  for threads in "${THREAD_COUNTS[@]}"; do

    psql -d "$DB" -v ON_ERROR_STOP=1 >/dev/null <<SQL
DROP TABLE IF EXISTS bench_table;

CREATE TABLE bench_table (
    id bigserial PRIMARY KEY,
    payload varchar(20)
);
SQL

    local output
    output="$(
      pgbench \
        -n \
        -c "$threads" \
        -j "$threads" \
        -t "$TX_PER_THREAD" \
        -M prepared \
        -f "$THROUGHPUT_SQL" \
        "$DB"
    )"

    local tps

    tps="$(
      printf '%s\n' "$output" |
        awk '
            /^tps = / {
                print $3;
                exit
            }
            '
    )"

    if [ -z "$tps" ]; then
      echo "ERROR: Could not parse pgbench TPS."
      printf '%s\n' "$output"
      exit 1
    fi

    local total_tx
    total_tx="$((threads * TX_PER_THREAD))"

    local elapsed

    elapsed="$(
      awk \
        -v tx="$total_tx" \
        -v tps="$tps" \
        'BEGIN {
                    printf "%.3f", tx / tps
                }'
    )"

    printf "Threads=%d  totalTx=%d  time=%.3fs  TPS=%.1f\n" \
      "$threads" \
      "$total_tx" \
      "$elapsed" \
      "$tps"
  done
}

echo
echo "PostgreSQL pgbench benchmark"
echo "Database: $DB"

run_read_benchmark
run_throughput_benchmark

echo
echo "========================================"
echo "DONE"
echo "========================================"
