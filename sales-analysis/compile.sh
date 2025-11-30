#!/bin/bash

echo "=== Sales Analysis - Compilation Script ==="
echo ""

# Clean previous builds
echo "• Cleaning previous builds..."
rm -rf out/*
mkdir -p out/main out/test

# Compile source code
echo "• Compiling source code..."
javac -d out/main src/com/analysis/model/*.java src/com/analysis/service/*.java src/com/analysis/*.java

if [ $? -eq 0 ]; then
    echo "  ✓ Source code compiled successfully"
else
    echo "  ✗ Source compilation failed"
    exit 1
fi

# Compile test code
echo "• Compiling test code..."
javac -cp "lib/junit-platform-console-standalone-1.10.1.jar:out/main" -d out/test test/com/analysis/service/*.java

if [ $? -eq 0 ]; then
    echo "  ✓ Test code compiled successfully"
else
    echo "  ✗ Test compilation failed"
    exit 1
fi

echo ""
echo "=== Compilation Complete ==="
echo "• Source classes: out/main/"
echo "• Test classes: out/test/"
