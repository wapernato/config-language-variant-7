#!/bin/sh
set -eu
ROOT=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
sh "$ROOT/scripts/build.sh"
JAVA=java
if [ -n "${JAVA_HOME:-}" ]; then JAVA="$JAVA_HOME/bin/java"; fi
exec "$JAVA" -cp "$ROOT/build/classes:$ROOT/.deps/antlr-4.13.2-complete.jar" ru.mirea.config.Main "$@"
