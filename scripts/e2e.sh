#!/usr/bin/env bash
set -euo pipefail

script_dir="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
repo_root="$(cd "$script_dir/.." && pwd)"
# shellcheck source=scripts/lib/android-env.sh
source "$script_dir/lib/android-env.sh"

avd_name="${OPENNGA_AVD_NAME:-opennga-api31}"
artifact_dir="$repo_root/build/e2e"
mkdir -p "$artifact_dir"

"$script_dir/doctor.sh" --e2e

device_serial="${OPENNGA_DEVICE_SERIAL:-}"
if [[ -n "$device_serial" ]] && ! adb devices | awk -v serial="$device_serial" '$1 == serial && $2 == "device" { found=1 } END { exit !found }'; then
  echo "OPENNGA_DEVICE_SERIAL is not online: $device_serial" >&2
  exit 1
fi

if [[ -z "$device_serial" ]]; then
  while read -r serial state _; do
    if [[ "$state" == "device" ]] \
        && [[ "$(adb -s "$serial" emu avd name 2>/dev/null | head -n 1 | tr -d '\r')" == "$avd_name" ]]; then
      device_serial="$serial"
      break
    fi
  done < <(adb devices -l | tail -n +2)
fi

if [[ -z "$device_serial" ]]; then
  if ! emulator -list-avds | grep -Fxq "$avd_name"; then
    echo "AVD does not exist: $avd_name" >&2
    exit 1
  fi
  emulator_port="${OPENNGA_EMULATOR_PORT:-5556}"
  device_serial="emulator-$emulator_port"
  emulator -avd "$avd_name" -port "$emulator_port" -no-snapshot-save -no-boot-anim \
    >"$artifact_dir/emulator.log" 2>&1 &
fi

export ANDROID_SERIAL="$device_serial"
adb_target=(adb -s "$device_serial")

capture_failure() {
  status=$?
  if (( status != 0 )); then
    "${adb_target[@]}" exec-out screencap -p >"$artifact_dir/failure.png" 2>/dev/null || true
    "${adb_target[@]}" logcat -d >"$artifact_dir/logcat.txt" 2>/dev/null || true
  fi
  exit "$status"
}
trap capture_failure EXIT

device_deadline=$((SECONDS + 120))
until [[ "$("${adb_target[@]}" get-state 2>/dev/null || true)" == "device" ]]; do
  if (( SECONDS >= device_deadline )); then
    echo "Device did not appear within 120 seconds: $device_serial" >&2
    exit 1
  fi
  sleep 2
done

boot_deadline=$((SECONDS + 180))
until [[ "$("${adb_target[@]}" shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" == "1" ]]; do
  if (( SECONDS >= boot_deadline )); then
    echo "Emulator did not finish booting within 180 seconds; see $artifact_dir/emulator.log" >&2
    exit 1
  fi
  sleep 2
done

cd "$repo_root"
./gradlew --no-daemon :nga_phone_base_3.0:connectedDebugAndroidTest \
  -Pandroid.testInstrumentationRunnerArguments.class=gov.anzong.androidnga.ImageHostWebViewE2ETest

if [[ "${OPENNGA_LIVE_E2E:-0}" == "1" ]]; then
  live_status=0
  ./gradlew --no-daemon :nga_phone_base_3.0:connectedDebugAndroidTest \
    -Pandroid.testInstrumentationRunnerArguments.class=gov.anzong.androidnga.LivePostImageE2ETest \
    -Pandroid.testInstrumentationRunnerArguments.liveE2e=true || live_status=$?
  if (( live_status == 0 )); then
    ./gradlew --no-daemon :nga_phone_base_3.0:connectedDebugAndroidTest \
      -Pandroid.testInstrumentationRunnerArguments.class=gov.anzong.androidnga.LiveBoardIconE2ETest \
      -Pandroid.testInstrumentationRunnerArguments.liveE2e=true || live_status=$?
  fi
  "${adb_target[@]}" exec-out screencap -p >"$artifact_dir/tid-47423852-instrumentation.png"
  if (( live_status != 0 )); then
    echo "Live instrumentation failed; screenshot saved under $artifact_dir." >&2
    exit "$live_status"
  fi

  ./gradlew --no-daemon :nga_phone_base_3.0:installDebug
  maestro_java_home="$(opennga_java17_home)"
  MAESTRO_CLI_NO_ANALYTICS=1 JAVA_HOME="$maestro_java_home" PATH="$maestro_java_home/bin:$PATH" \
    maestro test "$repo_root/e2e/maestro/live-post.yaml"
  "${adb_target[@]}" exec-out screencap -p >"$artifact_dir/tid-47423852-maestro.png"
fi
