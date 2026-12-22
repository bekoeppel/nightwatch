#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

IMAGE_NAME="nightwatch-builder"
OUTPUT_DIR="build-output"
GRADLE_CACHE_VOLUME="nightwatch-gradle-cache"
ANDROID_CACHE_VOLUME="nightwatch-android-cache" # keeps the debug signing key, so updates install in place

echo "Building base image..."
docker build --network host -t "$IMAGE_NAME" .

echo "Testing and building APKs..."
# Host networking: Docker's bridge drops large packets when a VPN with a smaller MTU is active.
docker run --rm --network host \
    -v "$(pwd):/project" \
    -v "$GRADLE_CACHE_VOLUME:/root/.gradle" \
    -v "$ANDROID_CACHE_VOLUME:/root/.android" \
    -e OWNER="$(id -u):$(id -g)" \
    "$IMAGE_NAME" \
    bash -c 'trap "chown -R $OWNER /project/app/build /project/build /project/.gradle /project/.kotlin 2>/dev/null || true" EXIT
             ./gradlew testDebugUnitTest assembleDebug assembleRelease --no-daemon'

mkdir -p "$OUTPUT_DIR"
cp app/build/outputs/apk/debug/app-debug.apk "$OUTPUT_DIR/"
cp app/build/outputs/apk/release/app-release-unsigned.apk "$OUTPUT_DIR/"
ls -lh "$OUTPUT_DIR"/*.apk
