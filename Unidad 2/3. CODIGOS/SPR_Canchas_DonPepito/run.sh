#!/usr/bin/env bash
set -e
cd "$(dirname "$0")"
JAVAC_BIN="/snap/android-studio/254/jbr/bin/javac"
JAVA_BIN="/snap/android-studio/254/jbr/bin/java"
if [ ! -x "$JAVAC_BIN" ]; then
  JAVAC_BIN="javac"
  JAVA_BIN="java"
fi
rm -rf bin/*
"$JAVAC_BIN" --release 21 -encoding UTF-8 -d bin -sourcepath src $(find src -name "*.java")
echo "Compilación exitosa. Iniciando servidor..."
exec "$JAVA_BIN" -cp bin Main "$@"
