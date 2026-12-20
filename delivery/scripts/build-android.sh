#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../apps/android"
gradle --no-daemon :timer:assembleDebug :teacher:assembleDebug :timer:assembleRelease :teacher:assembleRelease
OUT=../../output/android
mkdir -p "$OUT"
cp timer/build/outputs/apk/debug/timer-debug.apk "$OUT/timer-DEBUG-TEST-ONLY.apk"
cp teacher/build/outputs/apk/debug/teacher-debug.apk "$OUT/teacher-DEBUG-TEST-ONLY.apk"
cp timer/build/outputs/apk/release/timer-release-unsigned.apk "$OUT/timer-UNSIGNED.apk"
cp teacher/build/outputs/apk/release/teacher-release-unsigned.apk "$OUT/teacher-UNSIGNED.apk"
