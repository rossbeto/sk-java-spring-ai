#!/usr/bin/env bash
# Print a JAVA_HOME for JDK $1 (default 25) or newer. Looks at $JAVA_HOME, the Gradle toolchain cache,
# SDKMAN and /usr/lib/jvm; downloads Eclipse Temurin into .tools/ (checksum verified) when none is found.
# No sudo, nothing installed system-wide.
set -euo pipefail
want=${1:-25}
major() { "$1/bin/java" -XshowSettings:properties -version 2>&1 | awk -F'= ' '/java.specification.version/ {print $2; exit}'; }
ok() { [ -x "$1/bin/javac" ] && [ "$(major "$1")" -ge "$want" ] 2>/dev/null; }
for home in "${JAVA_HOME:-}" "$HOME"/.gradle/jdks/*"$want"* "$HOME"/.sdkman/candidates/java/"$want"* /usr/lib/jvm/*"$want"* "$PWD/.tools/jdk-$want"; do
  [ -n "$home" ] && [ -d "$home" ] || continue
  for candidate in "$home" "$home"/*; do
    if ok "$candidate"; then echo "$candidate"; exit 0; fi
  done
done
os=linux; [ "$(uname -s)" = Darwin ] && os=mac
arch=x64; case "$(uname -m)" in aarch64|arm64) arch=aarch64;; esac
api="https://api.adoptium.net/v3/assets/latest/$want/hotspot?os=$os&architecture=$arch&image_type=jdk&vendor=eclipse"
meta=$(curl -fsSL "$api")
url=$(printf '%s' "$meta" | python3 -c 'import json,sys; print(json.load(sys.stdin)[0]["binary"]["package"]["link"])')
sum=$(printf '%s' "$meta" | python3 -c 'import json,sys; print(json.load(sys.stdin)[0]["binary"]["package"]["checksum"])')
mkdir -p ".tools/jdk-$want"
archive=$(mktemp)
echo "downloading JDK $want from $url" >&2
curl -fsSL -o "$archive" "$url"
echo "$sum  $archive" | sha256sum -c --quiet - >&2
tar -xzf "$archive" -C ".tools/jdk-$want" --strip-components=1 && rm -f "$archive"
home="$PWD/.tools/jdk-$want"; [ -d "$home/Contents/Home" ] && home="$home/Contents/Home"
ok "$home" && echo "$home"
