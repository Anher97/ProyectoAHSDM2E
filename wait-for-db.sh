#!/bin/sh
set -e
host="db"
port=3306

echo "Esperando a que MariaDB esté disponible en $host:$port..."

until nc -z "$host" "$port"; do
  echo "MariaDB no está listo aún. Esperando..."
  sleep 2
done

echo "MariaDB está disponible. Iniciando aplicación..."
exec java -jar app.jar
