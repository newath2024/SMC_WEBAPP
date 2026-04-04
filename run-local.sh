#!/bin/bash
set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

if [[ -f "$SCRIPT_DIR/.env.local" ]]; then
    set -a
    source "$SCRIPT_DIR/.env.local"
    set +a
fi

export SPRING_PROFILES_ACTIVE=local
export LOCAL_SERVER_PORT="${LOCAL_SERVER_PORT:-8082}"

if [[ -z "$OPENAI_API_KEY" ]]; then
    echo "OPENAI_API_KEY is not set. TradingView screenshot import will stay disabled."
else
    echo "OPENAI_API_KEY loaded. TradingView screenshot import is enabled."
fi

if [[ -f "$SCRIPT_DIR/mvnw" ]]; then
    "$SCRIPT_DIR/mvnw" spring-boot:run
else
    mvn spring-boot:run
fi
