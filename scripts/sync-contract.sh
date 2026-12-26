#!/usr/bin/env bash
set -euo pipefail
cd "$(git -C "$(dirname "$0")" rev-parse --show-toplevel)"
source scripts/contract-common.sh
find_api_repo || { echo 'API repository not found.' >&2; exit 1; }
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
git -C "$api_repo" archive origin/develop contract/index.json contract/examples | tar -x -C "$tmp"
rm -rf app/src/test/resources/contract/index.json app/src/test/resources/contract/examples
mkdir -p app/src/test/resources/contract
cp -R "$tmp/contract/index.json" "$tmp/contract/examples" app/src/test/resources/contract/
