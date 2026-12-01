#!/bin/bash
# Emulator setup script for NoSpoilz
# Usage: ./scripts/setup_emulator.sh [api_level] [avd_name]

set -e

API_LEVEL=${1:-34}
AVD_NAME=${2:-nospoilz_test}
SYSTEM_IMAGE="system-images;android-${API_LEVEL};google_apis;x86_64"

echo "Setting up emulator for API level ${API_LEVEL} with AVD name: ${AVD_NAME}"

# Check if Android SDK is available
if [ -z "$ANDROID_HOME" ] && [ -z "$ANDROID_SDK_ROOT" ]; then
    echo "ERROR: ANDROID_HOME or ANDROID_SDK_ROOT not set"
    echo "Please set ANDROID_HOME to your Android SDK path"
    exit 1
fi

SDK_ROOT=${ANDROID_HOME:-$ANDROID_SDK_ROOT}
EMULATOR="${SDK_ROOT}/emulator/emulator"
AVDMANAGER="${SDK_ROOT}/cmdline-tools/latest/bin/avdmanager"
SDKMANAGER="${SDK_ROOT}/cmdline-tools/latest/bin/sdkmanager"

if [ ! -f "$EMULATOR" ]; then
    echo "ERROR: Emulator not found at $EMULATOR"
    exit 1
fi

# Install system image if not present
echo "Installing system image: ${SYSTEM_IMAGE}"
"$SDKMANAGER" --install "$SYSTEM_IMAGE" || true

# Create AVD if it doesn't exist
if ! "$EMULATOR" -list-avds | grep -q "^${AVD_NAME}$"; then
    echo "Creating AVD: ${AVD_NAME}"
    echo "no" | "$AVDMANAGER" create avd -n "${AVD_NAME}" -k "${SYSTEM_IMAGE}" --device "pixel" --force
else
    echo "AVD ${AVD_NAME} already exists"
fi

# Start emulator
echo "Starting emulator..."
"$EMULATOR" -avd "${AVD_NAME}" -no-snapshot-load -no-audio -no-window -gpu swiftshader_indirect &

EMULATOR_PID=$!

# Wait for boot
echo "Waiting for emulator to boot..."
"${SDK_ROOT}/platform-tools/adb" wait-for-device shell 'while [[ -z $(getprop sys.boot_completed) ]]; do sleep 1; done'

echo "Emulator booted successfully!"
echo "AVD Name: ${AVD_NAME}"
echo "Emulator PID: ${EMULATOR_PID}"
echo ""
echo "To enable accessibility service for testing:"
echo "  adb shell settings put secure enabled_accessibility_services com.example.nospoilz.debug/com.nospoilz.screen.NoSpoilzAccessibilityService"
echo "  adb shell settings put secure accessibility_enabled 1"
echo ""
echo "To run instrumented tests:"
echo "  ./gradlew connectedAndroidTest"

# Keep script running to keep emulator alive
wait $EMULATOR_PID