#!/usr/bin/env sh
# Minimal POSIX Gradle wrapper bootstrapper for CI environments where gradle is preinstalled or wrapper jar is added.
set -e
if [ -x "./gradle/wrapper/gradle-wrapper.jar" ] || [ -f "./gradle/wrapper/gradle-wrapper.jar" ]; then
  exec java -jar gradle/wrapper/gradle-wrapper.jar "$@"
elif command -v gradle >/dev/null 2>&1; then
  exec gradle "$@"
else
  echo "Gradle not found. Please open in Android Studio to generate gradle-wrapper.jar." >&2
  exit 1
fi
