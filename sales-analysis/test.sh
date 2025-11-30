#!/bin/bash

echo "=== Sales Analysis - Run Tests ==="
echo ""

# Check if compiled classes exist
if [ ! -d "out/test/com" ]; then
    echo "• Compiled test classes not found. Running compilation first..."
    ./compile.sh
    if [ $? -ne 0 ]; then
        echo "  ✗ Compilation failed. Cannot run tests."
        exit 1
    fi
    echo ""
fi

# Parse command line arguments
TEST_SELECTOR=""
SCAN_FLAG="--scan-class-path"

if [ "$1" == "csv" ]; then
    TEST_SELECTOR="--select-class com.analysis.service.CsvReaderTest"
    SCAN_FLAG=""
    echo "• Running CsvReaderTest only..."
elif [ "$1" == "service" ]; then
    TEST_SELECTOR="--select-class com.analysis.service.SalesAnalysisServiceTest"
    SCAN_FLAG=""
    echo "• Running SalesAnalysisServiceTest only..."
else
    echo "• Running all tests..."
fi

echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

# Run tests
java -jar lib/junit-platform-console-standalone-1.10.1.jar \
    --class-path out/main:out/test \
    --disable-banner \
    ${TEST_SELECTOR} \
    ${SCAN_FLAG}

TEST_EXIT_CODE=$?

echo ""
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"

if [ $TEST_EXIT_CODE -eq 0 ]; then
    echo "✓ All tests passed!"
else
    echo "✗ Some tests failed"
    exit 1
fi

echo ""
echo "Usage:"
echo "  • ./test.sh          - Run all tests"
echo "  • ./test.sh csv      - Run CsvReaderTest only"
echo "  • ./test.sh service  - Run SalesAnalysisServiceTest only"
