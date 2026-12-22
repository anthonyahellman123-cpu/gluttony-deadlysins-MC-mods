#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
out="$(mktemp -d)"
trap 'rm -rf "$out"' EXIT
javac --release 17 -d "$out" src/main/java/com/anthonyahellman/gluttony/wrath/WrathMath.java tests/WrathMathTest.java
java -cp "$out" WrathMathTest
