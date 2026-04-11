#!/usr/bin/env bash

set -euo pipefail

MAIN_BRANCH=main
RELEASE_BRANCH=release
VERSION_FILE=version.properties
NO_BUMP=0
SET_VERSION=""

cd "$(dirname "$0")"

usage() {
  echo "Usage: ./release.sh [--no-bump] [--version [VERSION]]"
}

parse_args() {
  while [[ $# -gt 0 ]]; do
    case "$1" in
      --no-bump)
        NO_BUMP=1
        ;;
      --version)
        if [[ $# -gt 1 && ! "$2" =~ ^- ]]; then
          SET_VERSION="$2"
          shift
        else
          read_version
          echo "v$VERSION_NAME ($VERSION_CODE)"
          exit 0
        fi
        ;;
      -h|--help)
        usage
        exit 0
        ;;
      *)
        echo "Unknown arg: $1"
        usage
        exit 1
        ;;
    esac
    shift
  done
}

require_clean_tree() {
  if ! git diff --quiet || ! git diff --cached --quiet; then
    echo "Worktree dirty. Commit or stash first."
    exit 1
  fi
}

require_branch() {
  local current_branch
  current_branch="$(git branch --show-current)"
  if [[ "$current_branch" != "$MAIN_BRANCH" ]]; then
    echo "Run from $MAIN_BRANCH. Current: $current_branch"
    exit 1
  fi
}

read_version() {
  VERSION_CODE="$(sed -n 's/^VERSION_CODE=//p' "$VERSION_FILE")"
  VERSION_NAME="$(sed -n 's/^VERSION_NAME=//p' "$VERSION_FILE")"
}

write_version() {
  printf 'VERSION_CODE=%s\nVERSION_NAME=%s\n' "$VERSION_CODE" "$VERSION_NAME" > "$VERSION_FILE"
}

bump_version() {
  local bump="$1"
  local major minor patch

  IFS=. read -r major minor patch <<<"$VERSION_NAME"

  case "$bump" in
    major)
      ((major += 1))
      minor=0
      patch=0
      ;;
    minor)
      ((minor += 1))
      patch=0
      ;;
    patch)
      ((patch += 1))
      ;;
    *)
      echo "Bad bump: $bump"
      exit 1
      ;;
  esac

  VERSION_CODE=$((VERSION_CODE + 1))
  VERSION_NAME="$major.$minor.$patch"
}

pick_bump() {
  local choice

  echo "Release bump?"
  select choice in major minor patch; do
    case "$choice" in
      major|minor|patch)
        BUMP="$choice"
        return
        ;;
    esac
    echo "Pick 1, 2, or 3."
  done
}

ensure_release_branch() {
  if git show-ref --verify --quiet "refs/heads/$RELEASE_BRANCH"; then
    return
  fi

  if git ls-remote --exit-code --heads origin "$RELEASE_BRANCH" >/dev/null 2>&1; then
    git fetch origin "$RELEASE_BRANCH:$RELEASE_BRANCH"
  else
    git branch "$RELEASE_BRANCH" "$MAIN_BRANCH"
  fi
}

merge_main_into_release() {
  git fetch origin "$RELEASE_BRANCH" "$MAIN_BRANCH" >/dev/null 2>&1 || true
  git checkout "$RELEASE_BRANCH"
  if git ls-remote --exit-code --heads origin "$RELEASE_BRANCH" >/dev/null 2>&1; then
    git pull --ff-only origin "$RELEASE_BRANCH"
  fi
  git merge --no-ff "$MAIN_BRANCH" -m "Merge branch '$MAIN_BRANCH' into $RELEASE_BRANCH"
  git checkout "$MAIN_BRANCH"
}

push_release() {
  git push origin "$MAIN_BRANCH"
  git push origin "$RELEASE_BRANCH"
}

parse_args "$@"
require_clean_tree
require_branch
read_version

if [[ -n "$SET_VERSION" ]]; then
  VERSION_NAME="$SET_VERSION"
  VERSION_CODE=$((VERSION_CODE + 1))
  write_version
  git add "$VERSION_FILE"
  git commit -m "Bump version to v$VERSION_NAME"
elif [[ "$NO_BUMP" -eq 0 ]]; then
  pick_bump
  bump_version "$BUMP"
  write_version

  git add "$VERSION_FILE"
  git commit -m "Bump version to v$VERSION_NAME"
else
  echo "No bump. Releasing v$VERSION_NAME"
fi

ensure_release_branch
merge_main_into_release
push_release

echo "Released v$VERSION_NAME"
