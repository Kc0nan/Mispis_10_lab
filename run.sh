#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
mkdir -p build
if command -v javac >/dev/null 2>&1; then
  compiler=(javac --release 17)
else
  compiler=(java -m jdk.compiler/com.sun.tools.javac.Main -source 17 -target 17)
fi
"${compiler[@]}" -encoding UTF-8 -parameters -d build src/main/java/university/*.java src/test/java/university/UniversityTest.java tools/ReverseEngineer.java
if [[ "${1:-}" == "--test" ]]; then
  java -cp build university.UniversityTest
else
  java -cp build university.Main "$@"
fi
