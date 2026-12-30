#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

usage() {
    cat <<'EOF'
Usage: ./grad.sh <command> [args...]

Commands:
  demo     Run Swing component demo (no database) [runUiDemo]
  server   Run Spring Boot server [bootRun]
  ui       Run Spring + Swing desktop app [runUi]
  test     Run tests [test]
  help     Show this help
EOF
}

cmd="${1:-help}"
if [ "$#" -gt 0 ]; then
    shift
fi

case "$cmd" in
    demo)   exec ./gradlew runUiDemo "$@" ;;
    server) exec ./gradlew bootRun "$@" ;;
    ui)     exec ./gradlew runUi "$@" ;;
    test)   exec ./gradlew test "$@" ;;
    help|-h|--help) usage ;;
    *)
        echo "Unknown command: $cmd" >&2
        usage >&2
        exit 1
        ;;
esac
