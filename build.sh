#!/bin/bash
# build.sh — Compiles all Java source files into the bin/ directory.
# Usage: ./build.sh

# Get the script's directory to ensure paths work from anywhere.
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"

echo "=== Block Blast — Build ==="

# Create the output directory if it doesn't exist.
mkdir -p "$SCRIPT_DIR/bin"

# Find all .java source files under src/ and compile them.
# -d bin/ specifies the output directory for .class files.
echo "Compiling source files..."
javac -d "$SCRIPT_DIR/bin" \
      -sourcepath "$SCRIPT_DIR/src" \
      "$SCRIPT_DIR/src/com/blockblast/Main.java"

# Check if compilation succeeded.
if [ $? -eq 0 ]; then
    echo "Build successful! Class files in bin/"
else
    echo "Build FAILED. Check errors above."
    exit 1
fi
