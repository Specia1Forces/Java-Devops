#!/usr/bin/env bash
set -euo pipefail

release_tag="$GITHUB_REF_NAME"
release_commit=$(git rev-parse "${GITHUB_SHA}^{commit}")
tags=$(git tag --merged "$release_commit" --list 'v*' --sort=version:refname)
previous_tag=''

while IFS= read -r tag; do
    if [[ "$tag" == "$release_tag" ]]; then
        break
    fi
    if [[ "$tag" =~ ^v[0-9]+\.[0-9]+\.[0-9]+$ ]]; then
        previous_tag="$tag"
    fi
done <<< "$tags"

range="$release_commit"
if [[ -n "$previous_tag" ]]; then
    range="$previous_tag..$release_commit"
fi

commits=$(git log --format='- `%h` %s' "$range")
{
    printf '## Changes in %s\n\n' "$release_tag"
    if [[ -n "$previous_tag" ]]; then
        printf 'Changes since `%s`.\n\n' "$previous_tag"
    fi
    printf '%s\n' "${commits:-No new commits in this release.}"
} > release-notes.md
