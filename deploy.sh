#!/usr/bin/env bash
set -euo pipefail

# Load optional local .env if present
if [ -f ".env" ]; then
  set -a
  source .env
  set +a
fi

RAW_NAME=$(grep -E '^studentName=' gradle.properties | cut -d'=' -f2- | tr -d '[:space:]')
SAFE_NAME=$(echo "${RAW_NAME:-demo}" | tr '[:upper:]' '[:lower:]' | tr -cd 'a-z0-9')
if [ -z "$SAFE_NAME" ]; then
  SAFE_NAME="demo"
fi
CAP_NAME="$(echo "${SAFE_NAME:0:1}" | tr '[:lower:]' '[:upper:]')${SAFE_NAME:1}"
PLUGIN_NAME="${CAP_NAME}Wand"

echo "==> Building ${PLUGIN_NAME} for student '${SAFE_NAME}'..."
if [ -x "./gradlew" ]; then
  ./gradlew build --no-daemon
else
  gradle build --no-daemon
fi

JAR_FILE=$(ls -t build/libs/${SAFE_NAME}-wand-*.jar | head -n 1)
if [ ! -f "$JAR_FILE" ]; then
  echo "ERROR: Could not find built JAR in build/libs/"
  exit 1
fi
echo "==> Built: $JAR_FILE"

if [ -z "${MC_SFTP_HOST:-}" ] || [ -z "${MC_SFTP_USER:-}" ] || [ -z "${MC_SFTP_PASS:-}" ]; then
  echo "ERROR: Missing SFTP credentials (MC_SFTP_HOST, MC_SFTP_USER, MC_SFTP_PASS)."
  echo "Ask your instructor to check Codespaces Secrets or .env."
  exit 1
fi

SFTP_PORT="${MC_SFTP_PORT:-22}"
PLUGINS_DIR="${MC_PLUGINS_DIR:-plugins}"
JAR_BASENAME=$(basename "$JAR_FILE")

echo "==> Uploading $JAR_BASENAME to ${MC_SFTP_HOST}:${SFTP_PORT}/${PLUGINS_DIR}/..."
curl --fail --silent --show-error --insecure \
  --user "${MC_SFTP_USER}:${MC_SFTP_PASS}" \
  -T "$JAR_FILE" \
  "sftp://${MC_SFTP_HOST}:${SFTP_PORT}/${PLUGINS_DIR}/${JAR_BASENAME}"

if [ -n "${MC_RCON_HOST:-}" ] && [ -n "${MC_RCON_PASS:-}" ]; then
  echo "==> Reloading ${PLUGIN_NAME} via RCON..."
  python3 scripts/rcon.py "plugman reload ${PLUGIN_NAME}" || python3 scripts/rcon.py "plugman load ${JAR_BASENAME%.jar}" || true
else
  echo "==> Skipping RCON reload (MC_RCON_HOST / MC_RCON_PASS not set)."
fi

echo ""
echo "Deployed! In Minecraft, type: /${SAFE_NAME}_wand"
