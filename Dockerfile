FROM ubuntu:latest
LABEL authors="andres.herrador"

# Etapa de compilación
FROM maven:3.9.6-eclipse-temurin-21 AS builder
WORKDIR /app
COPY . .
RUN mvn clean package -DskipTests

# Etapa de ejecución
FROM eclipse-temurin:21-jdk
WORKDIR /app
COPY --from=builder /app/target/*.jar app.jar
COPY wait-for-db.sh wait-for-db.sh
RUN chmod +x wait-for-db.sh

# Instalar netcat (nc)
RUN apt-get update && apt-get install -y netcat-openbsd && rm -rf /var/lib/apt/lists/*


EXPOSE 8080
ENTRYPOINT ["./wait-for-db.sh"]
