#!/usr/bin/env bash
# Запуск транслятора: при необходимости собирает проект, затем запускает jar.
# Пример: ./run.sh -o out.xml < examples/display.cfg
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
JAR="$ROOT/target/config-translator.jar"

if [ ! -f "$JAR" ]; then
    mvn -q -f "$ROOT/pom.xml" -DskipTests package >&2
fi

exec java -jar "$JAR" "$@"
