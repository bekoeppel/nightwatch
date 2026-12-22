# Nightwatch

A minimal night clock for Android. It shows the time in large digits, and nothing else.

- 24h time across the full screen width, in landscape
- Your own text and background colors (red on black by default)
- Follows the light in the room, and goes dimmer than Android's minimum brightness
- Shifts slightly every minute to prevent burn-in
- Runs as an app or as Android's screensaver while charging
- Asks for no permissions and has no internet access

Requires Android 8 or newer.

## Building

Requires Docker:

```bash
./docker-build.sh
```

Output: `build-output/app-debug.apk` and `build-output/app-release-unsigned.apk`

## Installing

```bash
adb install -r build-output/app-debug.apk
```

Tap the clock to show the settings button. To start the clock automatically while charging, choose "Use as screensaver" there and select Nightwatch.

## GitHub Actions

Every push to `main` runs the tests and uploads both APKs as artifacts. The release APK is signed if these repository secrets are set, and unsigned otherwise: `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`.

## License

[MIT](LICENSE)
