#!/bin/bash

echo "=== Sales Analysis - Run Application ==="
echo ""

# Check if compiled classes exist
if [ ! -d "out/main/com" ]; then
    echo "• Compiled classes not found. Running compilation first..."
    ./compile.sh
    if [ $? -ne 0 ]; then
        echo "  ✗ Compilation failed. Cannot run application."
        exit 1
    fi
    echo ""
fi

# Run the application
echo "• Running application..."
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

java -cp out/main com.analysis.Main

if [ $? -eq 0 ]; then
    echo ""
    echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
    echo "✓ Application completed successfully"
else
    echo ""
    echo "✗ Application exited with errors"
    exit 1
fi
