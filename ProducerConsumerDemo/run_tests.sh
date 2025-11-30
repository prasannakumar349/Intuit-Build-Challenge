#!/bin/bash

# Script to compile and run all unit tests
# Uses JUnit Platform Console Standalone
# Usage: ./run_tests.sh

echo "Running All Unit Tests"
echo "========================================="
echo ""

# Get the script directory
SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"
cd "$SCRIPT_DIR"

# Check if JUnit JAR exists
JUNIT_JAR="lib/junit-platform-console-standalone-1.10.1.jar"

if [ ! -f "$JUNIT_JAR" ]; then
    echo "Error: JUnit JAR not found at $JUNIT_JAR"
    echo "Please download it first. See README.md for instructions."
    exit 1
fi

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

echo "Running all unit tests..."
echo ""

# Run all tests using scan-class-path
java -jar "${JUNIT_JAR}" \
  --class-path "out" \
  --scan-class-path \
  --disable-banner

TEST_EXIT_CODE=$?

echo ""
if [ $TEST_EXIT_CODE -eq 0 ]; then
    echo "✓ All tests passed!"
else
    echo "Some tests failed!"
fi
echo ""

exit $TEST_EXIT_CODE
