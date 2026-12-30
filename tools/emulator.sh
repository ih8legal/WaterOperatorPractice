#!/usr/bin/env bash
# Runs the on-device test on CI's emulator and prints its screenshots into the log as small base64
# JPEGs, so that they can be looked at by an agent that can read logs but can't download files.
set -u
adb shell cmd uimode night "${NIGHT:-no}"
timeout -k 10 15m ./gradlew --no-daemon :app:connectedDebugAndroidTest
result=$?
rm -rf shots
adb pull /sdcard/Download/shots shots
for png in shots/*.png; do
  [ -f "$png" ] || continue
  convert "$png" -resize '400x>' -quality 62 shots/small.jpg
  echo "SHOT-BEGIN $(basename "$png" .png)"
  base64 -w 2000 shots/small.jpg
  echo "SHOT-END"
done
rm -f shots/small.jpg
if [ $result -ne 0 ]; then
  echo "FAILED TESTS"
  grep -h -A14 '<failure' -r app/build/outputs/androidTest-results --include='*.xml' | cut -c1-600
fi
exit $result
