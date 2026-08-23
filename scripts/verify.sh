#!/usr/bin/env bash
set -euo pipefail

script_dir="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
repo_root="$(cd "$script_dir/.." && pwd)"
# shellcheck source=scripts/lib/android-env.sh
source "$script_dir/lib/android-env.sh"

mode="${1:-full}"
if [[ "$mode" != "fast" && "$mode" != "full" ]]; then
  echo "Usage: $0 [fast|full]" >&2
  exit 2
fi

cd "$repo_root"
"$script_dir/doctor.sh"

gradle_tasks=(testDebugUnitTest :nga_phone_base_3.0:assembleDebug)
if [[ "$mode" == "full" ]]; then
  gradle_tasks+=(lintDebug)
fi

./gradlew --no-daemon --stacktrace "${gradle_tasks[@]}"
git diff --check
git diff --cached --check
