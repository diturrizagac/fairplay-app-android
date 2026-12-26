#!/usr/bin/env bash
# Locate the API relative to the main checkout, even from a worktree.
find_api_repo() {
  if [ -n "${FAIRPLAY_API_REPO:-}" ]; then
    api_repo=$FAIRPLAY_API_REPO
  else
    local common main
    common=$(git rev-parse --git-common-dir)
    common=$(cd "$common" && pwd -P)
    main=$(dirname "$common")
    api_repo="$(dirname "$main")/fairplay-api"
  fi
  git -C "$api_repo" rev-parse --git-dir >/dev/null 2>&1
}
