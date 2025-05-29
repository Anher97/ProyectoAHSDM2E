FROM ubuntu:latest
LABEL authors="andres.herrador"

# Etapa de construcción
FROM node:20-alpine AS builder
WORKDIR /app
COPY . .
RUN npm install && npm run build

# Etapa de producción
FROM nginx:alpine
WORKDIR /app
COPY --from=builder /app/dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY wait-for-backend.sh wait-for-backend.sh
RUN chmod +x wait-for-backend.sh

# Instalar netcat en Alpine
RUN apk add --no-cache netcat-openbsd

EXPOSE 80
ENTRYPOINT ["./wait-for-backend.sh"]