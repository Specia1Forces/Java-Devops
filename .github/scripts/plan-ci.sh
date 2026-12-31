#!/usr/bin/env bash
set -euo pipefail

should_build=false
target=''

case "$GITHUB_EVENT_NAME" in
    push)
        should_build=true

        if [[ "$GITHUB_REF_TYPE" == "branch" ]]; then
            if [[ -n "$BEFORE_SHA" ]] &&
                git cat-file -e "${BEFORE_SHA}^{commit}" 2>/dev/null &&
                git diff --quiet "$BEFORE_SHA" "$GITHUB_SHA" -- java-app/ .github/; then
                should_build=false
            fi

            if [[ "$should_build" == "true" ]]; then
                case "$GITHUB_REF_NAME" in
                    master) target=test ;;
                    feature/*)
                        if [[ "$ENABLE_DEV_DEPLOY" == "true" ]]; then
                            target=dev
                        fi
                        ;;
                esac
            fi
        fi
        ;;
    workflow_dispatch)
        if [[ ! "$RELEASE_TAG" =~ ^v[0-9]+\.[0-9]+\.[0-9]+$ || ! "$BUILD_RUN_ID" =~ ^[0-9]+$ ]]; then
            printf '%s\n' 'Enter a tag like v1.0.0 and the numeric build run ID.' >&2
            exit 1
        fi
        target=prod
        ;;
esac

{
    printf 'should_build=%s\n' "$should_build"
    printf 'target=%s\n' "$target"
    if [[ -n "$target" ]]; then
        printf 'matrix={"target":["%s"]}\n' "$target"
    fi
} >> "$GITHUB_OUTPUT"
