#!/bin/bash
set -e

SRC_DIR="src"
BIN_DIR="bin"

mkdir -p "$BIN_DIR"

# Collect all Java source files
SOURCES=$(find "$SRC_DIR" -name "*.java")

# Compile
javac -d "$BIN_DIR" $SOURCES

# Run
java -cp "$BIN_DIR" org.neonark.Main
