#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
./gradlew bootRun --args='--app.init=true --spring.main.web-application-type=none'
