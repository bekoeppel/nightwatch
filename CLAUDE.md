# Project: Nightwatch

A night clock for Android that shows only the time. Keep it minimal: no permissions, no internet, few settings.

## Build

Use the Docker builder — do NOT use `./gradlew` directly:

```bash
./docker-build.sh
```

This runs the unit tests and builds the debug and release APKs into `build-output/`.
