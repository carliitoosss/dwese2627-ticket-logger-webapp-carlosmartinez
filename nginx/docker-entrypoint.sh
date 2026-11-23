#!/bin/sh

# Detener el script si algún comando falla
set -e

# Carpeta donde se guardarán los certificados
CERT_DIR=/etc/nginx/certs

# Rutas de la clave privada y el certificado
KEY_FILE="$CERT_DIR/server.key"
CRT_FILE="$CERT_DIR/server.crt"

# Comprobar si faltan los certificados
if [ ! -f "$KEY_FILE" ] || [ ! -f "$CRT_FILE" ]; then

    echo "[nginx] Certificado no encontrado, generando uno autofirmado..."

    # Crear carpeta si no existe
    mkdir -p "$CERT_DIR"

    # Generar certificado autofirmado válido durante 365 días
    openssl req -x509 -nodes -days 365 \
        -newkey rsa:2048 \
        -keyout "$KEY_FILE" \
        -out "$CRT_FILE" \
        -subj "/C=ES/ST=Andalucia/L=Castilleja de la Cuesta/O=TicketLogger/OU=DAW/CN=localhost"

else
    echo "[nginx] Certificado ya existe, reutilizándolo."
fi

# Arrancar Nginx
echo "[nginx] Arrancando Nginx..."

exec nginx -g "daemon off;"
