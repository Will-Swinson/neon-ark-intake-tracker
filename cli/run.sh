#!/bin/bash
# ============================================================
# Neon Ark — Admin Warden Onboarding Console
# Compile and run script
# Usage: ./run.sh
# ============================================================

set -e

# Always run from the directory this script lives in
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

echo ""
echo "  Compiling Neon Ark Admin Console..."

# Collect all Java source files
find src -name "*.java" > /tmp/neonark_sources.txt

# Compile into bin/
mkdir -p bin
javac -d bin @/tmp/neonark_sources.txt
rm -f /tmp/neonark_sources.txt

# Copy the seed CSV onto the classpath so WardenService can load it
cp wardens.csv bin/wardens.csv

echo "  Compilation complete."
echo ""

# Run the application
java -cp bin org.neonark.cli.Main
