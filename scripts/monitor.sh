#!/usr/bin/env bash
# Monitoreo posterior al switch: observa la salud A TRAVÉS DEL PROXY durante una ventana.
# Si en algún momento no responde 200, termina con error (y el pipeline hace rollback).
#
# Uso: scripts/monitor.sh <segundos> [intervalo]
set -euo pipefail
source "$(dirname "$0")/comun.sh"

VENTANA="${1:?Indique la duración en segundos}"
INTERVALO="${2:-10}"
URL="http://localhost:$(valor_env PUERTO_PROXY)/api/health"
FIN=$(( $(date +%s) + VENTANA ))

log "Monitoreando $URL durante ${VENTANA}s (cada ${INTERVALO}s)"
while [ "$(date +%s)" -lt "$FIN" ]; do
    CODIGO=$(curl -s -o /tmp/salud.json -w '%{http_code}' "$URL" || echo 000)
    log "HTTP $CODIGO $(cat /tmp/salud.json 2>/dev/null || true)"
    if [ "$CODIGO" != "200" ]; then
        log "MONITOREO FALLIDO: la versión activa dejó de estar sana"
        exit 1
    fi
    sleep "$INTERVALO"
done
log "MONITOREO OK: ${VENTANA}s sin errores"
