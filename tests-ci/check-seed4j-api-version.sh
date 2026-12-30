#!/usr/bin/env bash

# Checks that seed4j-api gets a new version exactly when it changes (see CONTRIBUTING.md):
# - unchanged since its last published version (the baseline): its version is the baseline;
# - changed: its version is the next -SNAPSHOT version, japicmp checking that it is the right one.
# Usage: tests-ci/check-seed4j-api-version.sh [<git remote holding the release tags, default: origin>]

remote=${1:-origin}

cd "$(dirname "$0")/.." || exit 1

maven_value() {
  ./mvnw -q "$@" help:evaluate -DforceStdout
}

baseline=$(maven_value -N -Dexpression=seed4j-api.baseline-version)
version=$(maven_value -pl seed4j-api -Dexpression=project.version)

tag_exists() {
  git rev-parse -q --verify "refs/tags/$1" > /dev/null
}

fetch_tag() {
  # --depth=1 would turn a full clone into a shallow one: only for the shallow clones of the CI
  local depth=()
  if [[ $(git rev-parse --is-shallow-repository) == true ]]; then
    depth=(--depth=1)
  fi
  git fetch -q "${depth[@]}" "$remote" "refs/tags/$1:refs/tags/$1" 2> /dev/null
}

# true when the first version is strictly greater than the second one
greater_than() {
  [[ $1 != "$2" && $(printf '%s\n' "$1" "$2" | sort -V | tail -1) == "$1" ]]
}

baseline_tag=""
for tag in "seed4j-api-v$baseline" "v$baseline"; do
  if tag_exists "$tag" || fetch_tag "$tag"; then
    baseline_tag=$tag
    break
  fi
done

if [[ -z $baseline_tag ]]; then
  echo "*** seed4j-api: no tag seed4j-api-v$baseline or v$baseline for its baseline $baseline (remote: $remote)" >&2
  exit 1
fi

if git diff --quiet "$baseline_tag" -- seed4j-api/src/main; then
  if [[ $version != "$baseline" ]]; then
    echo "*** seed4j-api has not changed since $baseline: keep its version $baseline (it is $version)" >&2
    exit 1
  fi
  echo "seed4j-api: unchanged since $baseline_tag, version $version"
else
  if [[ $version != *-SNAPSHOT ]] || ! greater_than "${version%-SNAPSHOT}" "$baseline"; then
    echo "*** seed4j-api changed since $baseline: set its version to the next patch, minor or major -SNAPSHOT version after $baseline (japicmp tells which one), see CONTRIBUTING.md (it is $version)" >&2
    exit 1
  fi
  echo "seed4j-api: changed since $baseline_tag, version $version"
fi
