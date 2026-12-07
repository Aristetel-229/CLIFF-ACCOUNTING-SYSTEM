#!/bin/sh
# FinTrack - compile and run (macOS / Linux). Needs JDK 11+ and MySQL running.
cd "$(dirname "$0")" || exit 1
mkdir -p out
javac -encoding UTF-8 -cp "lib/*" -d out src/*/*.java || exit 1
java -cp "out:lib/*:resources" FinTrack