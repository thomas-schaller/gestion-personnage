#!/usr/bin/env bash
# Required jobs always run. Only their expensive steps depend on the diff.
# Run all relevant checks if the comparison cannot be established.
set -euo pipefail

required=true
if [[ -n "${BASE_SHA:-}" && -n "${HEAD_SHA:-}" ]] &&
   git cat-file -e "${BASE_SHA}^{commit}" 2>/dev/null &&
   git cat-file -e "${HEAD_SHA}^{commit}" 2>/dev/null; then
  range="${BASE_SHA}..${HEAD_SHA}"
  if [[ "${GITHUB_EVENT_NAME:-}" == pull_request ]]; then
    range="${BASE_SHA}...${HEAD_SHA}"
  fi
  if git diff --quiet --no-renames "$range" -- "$@"; then
    required=false
  else
    status=$?
    if [[ "$status" != 1 ]]; then
      echo "::warning::Unable to compare commits; running checks conservatively."
    fi
  fi
else
  echo "::warning::Missing comparison commits; running checks conservatively."
fi
printf 'required=%s\n' "$required" >> "$GITHUB_OUTPUT"
