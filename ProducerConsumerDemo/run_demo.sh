#!/bin/bash

# Script to run the main Producer-Consumer demo
# Usage: ./run_demo.sh

echo "Running Producer-Consumer Demo"
echo ""

# Get the script directory
SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"
cd "$SCRIPT_DIR"

# Check if classes are compiled
if [ ! -d "out" ] || [ -z "$(ls -A out/*.class 2>/dev/null)" ]; then
    echo "Classes not compiled. Compiling now..."
    ./compile.sh
    if [ $? -ne 0 ]; then
        echo "Compilation failed!"
        exit 1
    fi
    echo ""
fi

echo "Starting Producer-Consumer Demo..."
echo ""

java -cp out ProducerConsumerDemo

EXIT_CODE=$?

echo ""

if [ $EXIT_CODE -eq 0 ]; then
    echo "✓ Demo completed successfully!"
else
    echo "Demo exited with error code: $EXIT_CODE"
fi


exit $EXIT_CODE

