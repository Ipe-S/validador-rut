#!/usr/bin/env bash
# Funciones compartidas por los scripts del ambiente Blue-Green.
# Se cargan con: source "$(dirname "$0")/comun.sh"

RAIZ="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
DEPLOY="$RAIZ/deploy"
ENV_FILE="$DEPLOY/.env"
ACTIVE_CONF="$DEPLOY/nginx/activo/active.conf"
PREVIOUS_FILE="$DEPLOY/.previous_color"

# Crea deploy/.env desde el ejemplo la primera vez
[ -f "$ENV_FILE" ] || cp "$DEPLOY/.env.example" "$ENV_FILE"

compose() {
    docker compose --project-directory "$DEPLOY" -f "$DEPLOY/docker-compose.yml" --env-file "$ENV_FILE" "$@"
}

# Lee una variable de deploy/.env (ej. valor_env PUERTO_PROXY)
valor_env() {
    grep -E "^$1=" "$ENV_FILE" | tail -1 | cut -d= -f2-
}

# Escribe o reemplaza una variable en deploy/.env
fijar_env() {
    if grep -qE "^$1=" "$ENV_FILE"; then
        sed -i "s|^$1=.*|$1=$2|" "$ENV_FILE"
    else
        echo "$1=$2" >> "$ENV_FILE"
    fi
}

validar_color() {
    case "$1" in
        blue|green) ;;
        *) echo "ERROR: color inválido '$1' (use blue o green)" >&2; exit 2 ;;
    esac
}

otro_color() {
    [ "$1" = "blue" ] && echo green || echo blue
}

puerto_de() {
    if [ "$1" = "blue" ]; then valor_env PUERTO_BLUE; else valor_env PUERTO_GREEN; fi
}

# Color que hoy recibe el tráfico (blue si aún no hay nada configurado)
color_activo() {
    if [ -f "$ACTIVE_CONF" ] && grep -q "app-green" "$ACTIVE_CONF"; then echo green; else echo blue; fi
}

escribir_active_conf() {
    mkdir -p "$(dirname "$ACTIVE_CONF")"
    echo "set \$destino http://app-$1:8080;" > "$ACTIVE_CONF"
}

# Espera hasta que una URL de salud responda 200 (reintentos cada 2 s)
esperar_salud() {
    local url="$1" intentos="${2:-45}"
    for _ in $(seq 1 "$intentos"); do
        if curl -fs -o /dev/null "$url"; then return 0; fi
        sleep 2
    done
    return 1
}

log() {
    echo "[$(date '+%H:%M:%S')] $*"
}
