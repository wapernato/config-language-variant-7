#!/bin/sh
set -eu
ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
sh "$ROOT/scripts/build.sh"
JAVA=java
JAVAC=javac
if [ -n "${JAVA_HOME:-}" ]; then JAVA="$JAVA_HOME/bin/java"; JAVAC="$JAVA_HOME/bin/javac"; fi
CP="$ROOT/build/classes:$ROOT/.deps/antlr-4.13.2-complete.jar"
mkdir -p "$ROOT/build/tests"
find "$ROOT/tests" -name '*.java' | sed 's/.*/"&"/' > "$ROOT/build/tests.txt"
"$JAVAC" --release 17 -encoding UTF-8 -cp "$CP" -d "$ROOT/build/tests" @"$ROOT/build/tests.txt"
cd "$ROOT"
"$JAVA" -cp "$CP:$ROOT/build/tests" ru.mirea.config.TestSuite
