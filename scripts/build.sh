#!/bin/sh
set -eu
ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
JAVA=java
JAVAC=javac
if [ -n "${JAVA_HOME:-}" ]; then JAVA="$JAVA_HOME/bin/java"; JAVAC="$JAVA_HOME/bin/javac"; fi
JAR="$ROOT/.deps/antlr-4.13.2-complete.jar"
mkdir -p "$ROOT/.deps" "$ROOT/build/classes" "$ROOT/build/generated"
if [ ! -f "$JAR" ]; then
    curl --fail --location --retry 2 https://www.antlr.org/download/antlr-4.13.2-complete.jar -o "$JAR.tmp"
    mv "$JAR.tmp" "$JAR"
fi
EXPECTED=eae2dfa119a64327444672aff63e9ec35a20180dc5b8090b7a6ab85125df4d76
if command -v sha256sum > /dev/null 2>&1; then
    ACTUAL=$(sha256sum "$JAR" | cut -d ' ' -f 1)
else
    ACTUAL=$(shasum -a 256 "$JAR" | cut -d ' ' -f 1)
fi
if [ "$ACTUAL" != "$EXPECTED" ]; then echo "ANTLR SHA-256 mismatch" >&2; exit 3; fi
cd "$ROOT/src/main/antlr"
"$JAVA" -jar "$JAR" -visitor -no-listener -o "$ROOT/build/generated" Config.g4
find "$ROOT/src/main/java" "$ROOT/build/generated" -name '*.java' |
    sed 's/.*/"&"/' > "$ROOT/build/sources.txt"
"$JAVAC" --release 17 -encoding UTF-8 -cp "$JAR" -d "$ROOT/build/classes" @"$ROOT/build/sources.txt"
