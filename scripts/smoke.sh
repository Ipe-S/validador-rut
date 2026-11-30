#!/usr/bin/env bash
# Smoke test: ¿la ranura responde sana? Es el chequeo mínimo antes de correr la aceptación.
#
# Uso: scripts/smoke.sh <blue|green>
set -euo pipefail
source "$(dirname "$0")/comun.sh"

COLOR="${1:?Indique blue o green}"
validar_color "$COLOR"
URL="http://localhost:$(puerto_de "$COLOR")/api/health"

log "Smoke test contra $URL"
if ! esperar_salud "$URL" 15; then
    log "SMOKE FALLIDO: $URL no responde 200"
    exit 1
fi
CUERPO=$(curl -s "$URL")
echo "$CUERPO" | grep -q "\"color\":\"$COLOR\"" || { log "SMOKE FALLIDO: la respuesta no es de $COLOR: $CUERPO"; exit 1; }
log "SMOKE OK: $CUERPO"
