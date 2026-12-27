#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")"
if [ ! -f ./gradlew ]; then gradle wrapper --gradle-version 9.2.1; fi
sh ./gradlew clean build
