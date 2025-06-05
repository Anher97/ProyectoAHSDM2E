FROM node:20-alpine AS builder
WORKDIR /app
COPY . .
RUN npm install && npm run build

FROM nginx:alpine
WORKDIR /app

# Copiamos build y config de nginx
COPY --from=builder /app/dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf

# Añadir dockerize para esperar al backend
ADD https://github.com/jwilder/dockerize/releases/download/v0.6.1/dockerize-linux-amd64-v0.6.1.tar.gz dockerize.tar.gz
RUN tar -C /usr/local/bin -xzvf dockerize.tar.gz && rm dockerize.tar.gz

EXPOSE 80

ENTRYPOINT ["dockerize", "-wait", "tcp://backend:8080", "-timeout", "30s", "nginx", "-g", "daemon off;"]
