#!/usr/bin/env bash
# Usage: ./deploy.sh user@pi-address
set -euo pipefail
PI="${1:?Usage: ./deploy.sh user@pi-address}"

mvn -q clean package
ssh "$PI" "mkdir -p ~/dashboard"
# The Mac is the source of truth: config on the Pi is overwritten
scp -r target/dashboard.jar Dockerfile compose.yaml config "$PI:dashboard/"
# -t lets sudo ask for a password; --force-recreate restarts even if only config changed
ssh -t "$PI" "cd ~/dashboard && sudo docker compose up -d --build --force-recreate"
