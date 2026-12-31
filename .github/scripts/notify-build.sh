#!/usr/bin/env bash
set -euo pipefail

if [[ -z "${BUILD_WEBHOOK_URL:-}" ]]; then
    printf '%s\n' 'Discord notification skipped because BUILD_WEBHOOK_URL is unavailable.'
    exit 0
fi

printf -v message '**ShopAPI build**\nStatus: **%s**\nVersion: `%s`\nRef: `%s`\n[Open GitHub Actions run](%s)' \
    "$BUILD_STATUS" "$BUILD_VERSION" "$GITHUB_REF_NAME" "$BUILD_RUN_URL"
payload=$(jq -cn --arg content "$message" '{content: $content, allowed_mentions: {parse: []}}')

case "$BUILD_WEBHOOK_URL" in
    *\?*) webhook_url="$BUILD_WEBHOOK_URL&wait=true" ;;
    *) webhook_url="$BUILD_WEBHOOK_URL?wait=true" ;;
esac

if ! http_status=$(curl --silent --output /dev/null --write-out '%{http_code}' \
    --connect-timeout 5 --max-time 15 \
    --request POST --header 'Content-Type: application/json' \
    --data-binary "$payload" --url "$webhook_url"); then
    printf '%s\n' 'Discord notification failed during the HTTP request.' >&2
    exit 1
fi

case "$http_status" in
    2??) printf '%s\n' 'Discord build notification sent.' ;;
    *)
        printf 'Discord rejected the build notification (HTTP %s).\n' "$http_status" >&2
        exit 1
        ;;
esac
