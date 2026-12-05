#!/bin/sh
set -eu
ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
for NAME in server school geometry; do
    "$ROOT/run.sh" --output "$ROOT/output/$NAME.json" < "$ROOT/examples/$NAME.conf"
    echo "=== $NAME ==="
    cat "$ROOT/output/$NAME.json"
done
