#!/usr/bin/env bash
set -e
echo "Compilando APK de debug..."
if [ -x "./gradlew" ]; then
  ./gradlew assembleDebug
else
  gradle assembleDebug
fi
echo "APK gerado em: app/build/outputs/apk/debug/app-debug.apk"
