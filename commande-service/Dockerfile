# Étape 1 : Compilation avec Maven et JDK 17
FROM maven:3.9.6-eclipse-temurin-17-alpine AS builder
WORKDIR /app

COPY pom.xml .
RUN mvn -N install -DskipTests

COPY commande-service/pom.xml commande-service/
RUN mvn -f commande-service/pom.xml dependency:go-offline -B

COPY commande-service/src commande-service/src
RUN mvn -f commande-service/pom.xml clean package -DskipTests

# Étape 2 : Image d'exécution légère avec JRE 17
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

COPY --from=builder /app/commande-service/target/*.jar app.jar

EXPOSE 8084

ENTRYPOINT ["java", "-jar", "app.jar"]
