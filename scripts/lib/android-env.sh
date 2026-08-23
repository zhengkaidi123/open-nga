#!/usr/bin/env bash

# Shared environment discovery. This file is sourced by repository scripts.

if [[ -z "${JAVA_HOME:-}" ]]; then
  if command -v brew >/dev/null 2>&1 && [[ -d "$(brew --prefix openjdk@11 2>/dev/null)/libexec/openjdk.jdk/Contents/Home" ]]; then
    export JAVA_HOME="$(brew --prefix openjdk@11)/libexec/openjdk.jdk/Contents/Home"
  elif [[ -x /usr/libexec/java_home ]] && /usr/libexec/java_home -v 11 >/dev/null 2>&1; then
    export JAVA_HOME="$(/usr/libexec/java_home -v 11)"
  fi
fi

if [[ -n "${JAVA_HOME:-}" ]]; then
  export PATH="$JAVA_HOME/bin:$PATH"
fi

if [[ -z "${ANDROID_SDK_ROOT:-}" ]]; then
  if [[ -n "${ANDROID_HOME:-}" ]]; then
    export ANDROID_SDK_ROOT="$ANDROID_HOME"
  else
    export ANDROID_SDK_ROOT="$HOME/Library/Android/sdk"
  fi
fi
export ANDROID_HOME="$ANDROID_SDK_ROOT"
export PATH="$HOME/.maestro/bin:$ANDROID_SDK_ROOT/platform-tools:$ANDROID_SDK_ROOT/emulator:$PATH"

opennga_java17_home() {
  if [[ -n "${OPENNGA_JAVA17_HOME:-}" && -d "$OPENNGA_JAVA17_HOME" ]]; then
    printf '%s\n' "$OPENNGA_JAVA17_HOME"
  elif command -v brew >/dev/null 2>&1 \
      && [[ -d "$(brew --prefix openjdk@17 2>/dev/null)/libexec/openjdk.jdk/Contents/Home" ]]; then
    printf '%s/libexec/openjdk.jdk/Contents/Home\n' "$(brew --prefix openjdk@17)"
  elif [[ -x /usr/libexec/java_home ]] && /usr/libexec/java_home -v 17 >/dev/null 2>&1; then
    /usr/libexec/java_home -v 17
  else
    return 1
  fi
}
