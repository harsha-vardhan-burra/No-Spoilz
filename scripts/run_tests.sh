#!/bin/bash
# Test runner script for NoSpoilz
# Usage: ./scripts/run_tests.sh [test_type]
# test_type: unit | instrumented | all | coverage

set -e

TEST_TYPE=${1:-all}

echo "Running tests: ${TEST_TYPE}"

case $TEST_TYPE in
    unit)
        echo "Running JVM unit tests..."
        ./gradlew test --no-daemon
        ;;
    instrumented)
        echo "Running instrumented tests..."
        # Check if emulator is running
        if ! adb devices | grep -q "emulator"; then
            echo "ERROR: No emulator/device connected"
            echo "Run ./scripts/setup_emulator.sh first"
            exit 1
        fi
        ./gradlew connectedAndroidTest --no-daemon
        ;;
    coverage)
        echo "Running tests with coverage..."
        ./gradlew koverReport --no-daemon
        echo "Coverage report available at: $(find . -name 'index.html' -path '*/kover/html/*' | head -1)"
        ;;
    all)
        echo "Running all JVM tests..."
        ./gradlew test --no-daemon
        echo ""
        echo "Checking for connected device for instrumented tests..."
        if adb devices | grep -q "emulator"; then
            echo "Running instrumented tests..."
            ./gradlew connectedAndroidTest --no-daemon
        else
            echo "No emulator/device found. Skipping instrumented tests."
            echo "Run ./scripts/setup_emulator.sh to start an emulator."
        fi
        ;;
    lint)
        echo "Running lint checks..."
        ./gradlew ktlintCheck detekt lint --no-daemon
        ;;
    *)
        echo "Unknown test type: $TEST_TYPE"
        echo "Usage: $0 [unit|instrumented|all|coverage|lint]"
        exit 1
        ;;
esac

echo "Tests completed!"