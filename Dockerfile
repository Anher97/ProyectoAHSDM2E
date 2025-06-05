FROM maven:3.9.6-eclipse-temurin-21 AS builder
WORKDIR /app
COPY . .
RUN mvn clean package -DskipTests

FROM eclipse-temurin:21-jdk
WORKDIR /app

# Copiamos el JAR desde la etapa de construcción
COPY --from=builder /app/target/*.jar app.jar

# Añadir dockerize (espera a DB)
ADD https://github.com/jwilder/dockerize/releases/download/v0.6.1/dockerize-linux-amd64-v0.6.1.tar.gz dockerize.tar.gz
RUN tar -C /usr/local/bin -xzvf dockerize.tar.gz && rm dockerize.tar.gz

EXPOSE 8080

ENTRYPOINT ["dockerize", "-wait", "tcp://db:3306", "-timeout", "30s", "java", "-jar", "app.jar"]
