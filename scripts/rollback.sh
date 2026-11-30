#!/usr/bin/env bash
# ROLLBACK: devuelve el tráfico a la ranura anterior con un solo comando.
#
# Uso: scripts/rollback.sh
#
# Lo usa el deployment pipeline de forma automática si falla el monitoreo
# posterior al switch, y también se puede ejecutar a mano (rollback asistido).
set -euo pipefail
source "$(dirname "$0")/comun.sh"

if [ ! -f "$PREVIOUS_FILE" ]; then
    log "ERROR: no hay ranura anterior registrada (¿hubo un switch antes?)"
    exit 1
fi

ANTERIOR=$(cat "$PREVIOUS_FILE")
FALLIDA=$(color_activo)
validar_color "$ANTERIOR"

log "ROLLBACK: devolviendo el tráfico de $FALLIDA a $ANTERIOR"
escribir_active_conf "$ANTERIOR"
compose exec -T proxy nginx -s reload
rm -f "$PREVIOUS_FILE"

URL_PROXY="http://localhost:$(valor_env PUERTO_PROXY)/api/health"
if esperar_salud "$URL_PROXY" 15; then
    log "ROLLBACK ejecutado. Versión activa: $(curl -s "$URL_PROXY")"
else
    log "ERROR: después del rollback el proxy no responde sano"
    exit 1
fi

# Se guarda el log de la ranura fallida para analizarla y luego se detiene
compose logs --no-color --tail 200 "app-$FALLIDA" > "$DEPLOY/fallida-$FALLIDA.log" 2>&1 || true
compose stop "app-$FALLIDA" >/dev/null 2>&1 || true
log "Ranura $FALLIDA detenida (log en deploy/fallida-$FALLIDA.log)"
