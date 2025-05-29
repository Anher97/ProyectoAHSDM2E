#!/bin/sh
set -e
host="backend"
port=8080

echo "Esperando a que el backend esté disponible en $host:$port..."

until nc -z "$host" "$port"; do
  echo "Backend no está listo aún. Esperando..."
  sleep 2
done

echo "Backend está disponible. Iniciando NGINX..."
exec nginx -g 'daemon off;'
