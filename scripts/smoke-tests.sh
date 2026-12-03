#!/usr/bin/env sh
# Kept for compatibility: the full build compiles everything and runs every test.
set -eu
exec "$(dirname "$0")/../build.sh" "$@"
