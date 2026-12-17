#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
case "${1:---check}" in
  --check) flags=(--dry-run --set-exit-if-changed) ;;
  --write) flags=() ;;
  *) echo "Usage: bash format.sh [--check|--write]" >&2; exit 2 ;;
esac
name=ktfmt-0.54-jar-with-dependencies.jar
jar="${KTFMT_JAR:-${XDG_CACHE_HOME:-$HOME/.cache}/pixelhem/$name}"
if [[ ! -f "$jar" && -z "${KTFMT_JAR:-}" ]]; then
  mkdir -p "$(dirname "$jar")"
  tmp=$(mktemp "$jar.XXXXXX")
  trap 'rm -f "$tmp"' EXIT
  curl -fsS "https://repo.maven.apache.org/maven2/com/facebook/ktfmt/0.54/$name" -o "$tmp"
  mv "$tmp" "$jar"
fi
expected=5e7eb28a0b2006d1cefbc9213bfc73a8191ec2f85d639ec4fc4ec0cd04212e82
actual=$(shasum -a 256 < "$jar")
[[ ${actual%% *} == "$expected" ]] || { echo "Invalid ktfmt checksum" >&2; exit 1; }
exec "${JAVA_HOME:+$JAVA_HOME/bin/}java" -jar "$jar" --kotlinlang-style ${flags[@]+"${flags[@]}"} app/src app/build.gradle.kts settings.gradle.kts
