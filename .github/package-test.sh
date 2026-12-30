#!/usr/bin/env bash
# Called by projection-tools' ci/build.sh (the job has a JDK).
set -euo pipefail
bash native/tests/run.sh
