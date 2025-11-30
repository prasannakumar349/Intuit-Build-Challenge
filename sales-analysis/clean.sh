#!/bin/bash

echo "=== Sales Analysis - Clean Build ==="
echo ""

echo "• Removing compiled classes..."
rm -rf out/*

if [ $? -eq 0 ]; then
    echo "  ✓ Build cleaned successfully"
    echo "  • Removed: out/ directory contents"
else
    echo "  ✗ Clean failed"
    exit 1
fi

echo ""
echo "Next steps:"
echo "  • ./compile.sh  - Compile source and tests"
echo "  • ./run.sh      - Run the application"
echo "  • ./test.sh     - Run all tests"
