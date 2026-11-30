#!/usr/bin/env bash
# Despliega una imagen en una ranura (blue o green) SIN moverle tráfico.
#
# Uso: scripts/deploy.sh <blue|green> <imagen> [simular_falla]
#   ej: scripts/deploy.sh green ghcr.io/ipe-s/validador-rut:1.0.1-abc1234
#
# Si el proxy no está arriba, lo levanta apuntando a la ranura activa (blue por defecto).
set -euo pipefail
source "$(dirname "$0")/comun.sh"

COLOR="${1:?Indique blue o green}"
IMAGEN="${2:?Indique la imagen a desplegar}"
FALLA="${3:-ninguna}"
validar_color "$COLOR"
COLOR_MAYUS=$(echo "$COLOR" | tr '[:lower:]' '[:upper:]')

fijar_env "IMAGEN_$COLOR_MAYUS" "$IMAGEN"
fijar_env "SIMULAR_FALLA_$COLOR_MAYUS" "$FALLA"

log "Desplegando $IMAGEN en la ranura $COLOR (simular_falla=$FALLA)"
# --no-deps: solo esa ranura; la otra sigue atendiendo como si nada
compose up -d --no-deps --force-recreate "app-$COLOR"

if [ ! -f "$ACTIVE_CONF" ]; then
    escribir_active_conf blue
fi
compose up -d --no-deps proxy

PUERTO=$(puerto_de "$COLOR")
if esperar_salud "http://localhost:$PUERTO/api/health"; then
    log "Ranura $COLOR arriba: $(curl -s "http://localhost:$PUERTO/api/health")"
else
    log "ERROR: la ranura $COLOR no respondió sana a tiempo"
    compose logs --tail 40 "app-$COLOR" || true
    exit 1
fi
