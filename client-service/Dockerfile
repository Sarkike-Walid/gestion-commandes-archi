# Étape 1 : Compilation avec Maven et JDK 17
FROM maven:3.9.6-eclipse-temurin-17-alpine AS builder
WORKDIR /app

COPY pom.xml .
RUN mvn -N install -DskipTests

COPY client-service/pom.xml client-service/
RUN mvn -f client-service/pom.xml dependency:go-offline -B

COPY client-service/src client-service/src
RUN mvn -f client-service/pom.xml clean package -DskipTests

# Étape 2 : Image d'exécution légère avec JRE 17
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

COPY --from=builder /app/client-service/target/*.jar app.jar

EXPOSE 8082

ENTRYPOINT ["java", "-jar", "app.jar"]
