#!/bin/bash
# Runs the Block Blast game from compiled class files.
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"

echo "=== Block Blast — Run ==="

if [ ! -d "$SCRIPT_DIR/bin" ]; then
    echo "bin/ directory not found. Running build first..."
    bash "$SCRIPT_DIR/build.sh"
fi

echo "Starting game..."
java -cp "$SCRIPT_DIR/bin" com.blockblast.Main
