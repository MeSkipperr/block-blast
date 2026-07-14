#!/bin/bash
# run.sh — Runs the Block Blast game from compiled class files.
# Usage: ./run.sh

# Get the script's directory to ensure paths work from anywhere.
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"

echo "=== Block Blast — Run ==="

# Check if bin/ directory exists with compiled classes.
if [ ! -d "$SCRIPT_DIR/bin" ]; then
    echo "bin/ directory not found. Running build first..."
    bash "$SCRIPT_DIR/build.sh"
fi

# Run the game.
# -cp bin/ sets the classpath to the bin/ directory.
# com.blockblast.Main is the fully-qualified class name of the entry point.
echo "Starting game..."
java -cp "$SCRIPT_DIR/bin" com.blockblast.Main
