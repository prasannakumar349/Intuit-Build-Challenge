#!/bin/bash

# Script to compile all source and test files
# Usage: ./compile.sh

echo "Compiling Producer-Consumer Demo"
echo ""

# Get the script directory
SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"
cd "$SCRIPT_DIR"

# Create output directory
mkdir -p out

echo "Step 1: Compiling main source files..."
javac -d out src/*.java

if [ $? -ne 0 ]; then
    echo "Compilation of main classes failed!"
    exit 1
fi

echo "✓ Main classes compiled successfully!"
echo ""

echo "Step 2: Compiling test source files..."
javac -d out \
  -cp "out:lib/junit-platform-console-standalone-1.10.1.jar" \
  test/*.java

if [ $? -ne 0 ]; then
    echo "Compilation of test classes failed!"
    exit 1
fi

echo "✓ Test classes compiled successfully!"
echo ""
echo "✓ All files compiled successfully!"
echo ""

