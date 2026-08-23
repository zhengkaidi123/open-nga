#!/usr/bin/env bash
set -u

script_dir="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
repo_root="$(cd "$script_dir/.." && pwd)"
# shellcheck source=scripts/lib/android-env.sh
source "$script_dir/lib/android-env.sh"

require_e2e=false
if [[ "${1:-}" == "--e2e" ]]; then
  require_e2e=true
elif [[ -n "${1:-}" ]]; then
  echo "Usage: $0 [--e2e]" >&2
  exit 2
fi

failures=0

pass() { printf '[OK] %s\n' "$1"; }
fail() { printf '[FAIL] %s\n' "$1" >&2; failures=$((failures + 1)); }
optional() { printf '[OPTIONAL] %s\n' "$1"; }

if [[ -x "$repo_root/gradlew" ]]; then
  pass "Gradle Wrapper is executable"
else
  fail "Gradle Wrapper is missing or not executable"
fi

if command -v java >/dev/null 2>&1; then
  java_version="$(java -version 2>&1 | head -n 1)"
  java_major="$(printf '%s' "$java_version" | sed -E 's/.*version "([0-9]+).*/\1/')"
  if [[ "$java_major" == "11" ]]; then
    pass "Java: $java_version"
  else
    fail "Gradle requires JDK 11, found: $java_version"
  fi
else
  fail "JDK not found; install JDK 11 or set JAVA_HOME"
fi

if [[ -d "$ANDROID_SDK_ROOT" ]]; then
  pass "Android SDK: $ANDROID_SDK_ROOT"
else
  fail "Android SDK not found at $ANDROID_SDK_ROOT"
fi

for package_dir in \
  "platforms/android-31" \
  "build-tools/30.0.2" \
  "platform-tools"; do
  if [[ -d "$ANDROID_SDK_ROOT/$package_dir" ]]; then
    pass "SDK package: $package_dir"
  else
    fail "Missing SDK package: $package_dir"
  fi
done

if command -v adb >/dev/null 2>&1; then
  pass "adb: $(command -v adb)"
else
  fail "adb not found"
fi

if $require_e2e; then
  if command -v emulator >/dev/null 2>&1; then
    pass "emulator: $(command -v emulator)"
  else
    fail "Android Emulator not found"
  fi

  if [[ -d "$ANDROID_SDK_ROOT/system-images/android-31/google_apis/x86_64" ]]; then
    pass "Android 31 Google APIs x86_64 image"
  else
    fail "Missing Android 31 Google APIs x86_64 image"
  fi

  if command -v maestro >/dev/null 2>&1; then
    if maestro_java_home="$(opennga_java17_home)"; then
      if maestro_output="$(MAESTRO_CLI_NO_ANALYTICS=1 JAVA_HOME="$maestro_java_home" PATH="$maestro_java_home/bin:$PATH" maestro --version 2>/dev/null)"; then
        maestro_version="$(printf '%s\n' "$maestro_output" | tail -n 1)"
        if [[ "$maestro_version" == "2.8.0" ]]; then
          pass "Maestro: $maestro_version"
        else
          fail "Maestro 2.8.0 is required, found: $maestro_version"
        fi
      else
        fail "Maestro version check failed"
      fi
    else
      fail "Maestro requires JDK 17"
    fi
  elif [[ "${OPENNGA_LIVE_E2E:-0}" == "1" ]]; then
    fail "Maestro is required for OPENNGA_LIVE_E2E=1"
  else
    optional "Maestro is not installed; deterministic instrumentation can still run"
  fi
fi

if (( failures > 0 )); then
  printf '\nEnvironment has %d blocking problem(s). See docs/HARNESS.md.\n' "$failures" >&2
  exit 1
fi

printf '\nEnvironment is ready for %s.\n' "$($require_e2e && echo 'Android E2E' || echo 'Android builds')"
