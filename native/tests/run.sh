#!/usr/bin/env bash
# Host only: NemWifi against a fake WifiManager and Handler. Needs a JDK.
set -euo pipefail
N=$(cd "$(dirname "$0")/.." && pwd)
W=$(mktemp -d)
trap 'rm -rf "$W"' EXIT
javac --release 8 -nowarn -Xlint:-options -d "$W" "$N/NemWifi.java" $(find "$N/tests" -name '*.java')
java -cp "$W" com.hkmc.wifisettings.NemWifiTest
