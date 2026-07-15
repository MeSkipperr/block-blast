#!/bin/bash
# Compiles all Java source files into the bin/ directory.
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"

echo "=== Block Blast — Build ==="

mkdir -p "$SCRIPT_DIR/bin"

echo "Compiling source files..."
javac -d "$SCRIPT_DIR/bin" \
      -sourcepath "$SCRIPT_DIR/src" \
      "$SCRIPT_DIR/src/com/blockblast/Main.java"

if [ $? -eq 0 ]; then
    echo "Build successful! Class files in bin/"
else
    echo "Build FAILED. Check errors above."
    exit 1
fi
