
# Imagen oficial de Nginx con Alpine Linux
FROM nginx:1.27-alpine

# Instalamos OpenSSL para generar certificados autofirmados
RUN apk add --no-cache openssl

# Copiamos nuestra configuración de Nginx
COPY nginx.conf /etc/nginx/nginx.conf

# Copiamos el script de entrada al contenedor
COPY docker-entrypoint.sh /docker-entrypoint.sh

# Damos permisos de ejecución al script
RUN chmod +x /docker-entrypoint.sh

# Ejecutamos el script al arrancar el contenedor
ENTRYPOINT ["/docker-entrypoint.sh"]
