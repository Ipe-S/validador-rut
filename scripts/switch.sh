#!/usr/bin/env bash
# Mueve el 100 % del tráfico a una ranura (switch Blue-Green), sin downtime.
#
# Uso: scripts/switch.sh <blue|green>
#
# Guarda el color anterior en deploy/.previous_color para poder hacer rollback.
set -euo pipefail
source "$(dirname "$0")/comun.sh"

NUEVO="${1:?Indique blue o green}"
validar_color "$NUEVO"
ANTERIOR=$(color_activo)

if [ "$NUEVO" = "$ANTERIOR" ] && [ -f "$ACTIVE_CONF" ]; then
    log "El tráfico ya está en $NUEVO; no hay nada que cambiar"
    exit 0
fi

# Nunca mover tráfico a una ranura que no está sana
if ! curl -fs -o /dev/null "http://localhost:$(puerto_de "$NUEVO")/api/health"; then
    log "ERROR: $NUEVO no está sana; el tráfico se queda en $ANTERIOR"
    exit 1
fi

echo "$ANTERIOR" > "$PREVIOUS_FILE"
escribir_active_conf "$NUEVO"
# reload: Nginx toma la config nueva sin cortar las conexiones en curso
compose exec -T proxy nginx -s reload

URL_PROXY="http://localhost:$(valor_env PUERTO_PROXY)/api/health"
sleep 1
log "SWITCH $ANTERIOR → $NUEVO. El proxy responde: $(curl -s "$URL_PROXY")"
