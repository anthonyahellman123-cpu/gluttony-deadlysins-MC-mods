#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
tmp="$(mktemp -d)"
trap 'rm -rf "$tmp"' EXIT
javac --release 17 -d "$tmp" src/main/java/com/anthonyahellman/gluttony/envy/EnvyMath.java tests/EnvyMathTest.java
java -cp "$tmp" EnvyMathTest
