#!/usr/bin/env bash
set -euo pipefail
usage() { echo 'Usage: scripts/check.sh [fast|full] [--record]' >&2; exit 2; }
level=full
record=false
if [ "$#" -gt 0 ]; then level=$1; shift; fi
case "$level" in fast|full) ;; *) usage ;; esac
if [ "$#" -gt 0 ]; then [ "$1" = --record ] || usage; record=true; shift; fi
[ "$#" -eq 0 ] || usage
[ "$level" = full ] || [ "$record" = false ] || usage
cd "$(git -C "$(dirname "$0")" rev-parse --show-toplevel)"
if [ "$record" = true ]; then
  [ -z "$(git status --porcelain --untracked-files=all)" ] || { echo 'Refusing to record: worktree is not clean.' >&2; exit 1; }
  head_before=$(git rev-parse HEAD)
  remote=$(git remote get-url origin)
  case "$remote" in
    https://github.com/*|http://github.com/*) repo=${remote#*github.com/} ;;
    git@github.com:*) repo=${remote#git@github.com:} ;;
    ssh://git@github.com/*) repo=${remote#ssh://git@github.com/} ;;
    *) echo 'Refusing to record: origin is not a supported GitHub URL.' >&2; exit 1 ;;
  esac
  repo=${repo%.git}
  case "$repo" in */*) ;; *) echo 'Refusing to record: invalid origin.' >&2; exit 1 ;; esac
  git ls-remote --heads origin 2>/dev/null | awk -v head="$head_before" '$1 == head { found=1 } END { exit !found }' || { echo 'Refusing to record: HEAD is not on an origin branch (or origin is unreachable).' >&2; exit 1; }
fi
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
result=0
if [ "$level" = full ]; then
  source scripts/contract-common.sh
  if find_api_repo; then
    [ "$record" = false ] || git -C "$api_repo" fetch --quiet origin develop
    git -C "$api_repo" archive origin/develop contract/index.json contract/examples | tar -x -C "$tmp"
    diff -q "$tmp/contract/index.json" app/src/test/resources/contract/index.json || result=1
    diff -qr "$tmp/contract/examples" app/src/test/resources/contract/examples || result=1
  elif [ "$record" = true ] || [ -n "${FAIRPLAY_API_REPO:-}" ]; then
    echo 'API repository not found; the contract cannot be compared.' >&2; exit 1
  else
    echo 'API repository not found; contract comparison skipped.'
  fi
fi
if [ -z "${JAVA_HOME:-}" ] || [ ! -x "$JAVA_HOME/bin/java" ] ||
  ! "$JAVA_HOME/bin/java" -version 2>&1 | head -1 | grep -Eq 'version "17([.]|"|\+)'; then
  if [ -d /opt/homebrew/opt/openjdk@17 ]; then export JAVA_HOME=/opt/homebrew/opt/openjdk@17; fi
fi
if [ ! -f local.properties ] && [ -z "${ANDROID_HOME:-}" ]; then
  export ANDROID_HOME="$HOME/Library/Android/sdk"
fi
if [ "$result" -eq 0 ]; then
  rm -rf app/build/test-results/testDebugUnitTest
  ./gradlew testDebugUnitTest --rerun-tasks --console=plain || result=$?
  if [ "$result" -eq 0 ]; then
    count=$(python3 -c 'import glob,sys,xml.etree.ElementTree as ET
files = glob.glob("app/build/test-results/testDebugUnitTest/TEST-*.xml")
try:
    roots = [ET.parse(f).getroot() for f in files]
    print(sum(int(r.get("tests", 0)) - int(r.get("failures", 0)) - int(r.get("errors", 0)) - int(r.get("skipped", 0)) for r in roots))
except (OSError, ValueError, ET.ParseError):
    sys.exit(1)') || count=
    if [ -z "$count" ] || [ "$count" -eq 0 ]; then echo 'Could not determine passed test count.' >&2; result=1; fi
  fi
  if [ "$result" -eq 0 ] && [ "$level" = full ]; then
    ./gradlew assembleDebug assembleRelease --console=plain || result=$?
  fi
fi
if [ "$record" = true ]; then
  if [ "$(git rev-parse HEAD)" != "$head_before" ] || [ -n "$(git status --porcelain --untracked-files=all)" ]; then echo 'Refusing to record: HEAD or worktree changed during checks.' >&2; exit 1; fi
  if [ "$result" -eq 0 ]; then state=success; description="$count tests passed"; else state=failure; description='Full checks failed'; fi
  gh api "repos/$repo/statuses/$head_before" -f state="$state" -f context=local/full -f description="$description" >/dev/null
fi
exit "$result"
