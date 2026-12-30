# Wi-Fi Connection Fix

Fixes the "network error" when choosing a Wi-Fi network while the car is on another one.

A [NEMESIS](https://github.com/xwtk/hmg_nemesis) package (`id=wifi.connect-fix`) for the Gen5W head unit.

## Building

- Package zip: `python3 tools/make_nemesis_package.py <this folder> -o wifi.connect-fix.zip` from the NEMESIS repository.
- `files/porter/` is a fingerprint pack made by `native/build.py` with the NEMESIS porter. The stock app it is made from belongs to
  the manufacturer and is not published.

It ports onto firmware V014 and newer (12 builds checked). V011 has another version of the Wi-Fi settings, and refuses it.

## Tests

`bash native/tests/run.sh` (host only: `NemWifi` against a fake WifiManager; needs a JDK).

## License

AGPL-3.0: see `LICENSE`.
