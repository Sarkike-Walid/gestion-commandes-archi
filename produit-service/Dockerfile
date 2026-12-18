# Étape 1 : Compilation avec Maven et JDK 17
FROM maven:3.9.6-eclipse-temurin-17-alpine AS builder
WORKDIR /app

COPY pom.xml .
RUN mvn -N install -DskipTests

COPY produit-service/pom.xml produit-service/
RUN mvn -f produit-service/pom.xml dependency:go-offline -B

COPY produit-service/src produit-service/src
RUN mvn -f produit-service/pom.xml clean package -DskipTests

# Étape 2 : Image d'exécution légère avec JRE 17
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

COPY --from=builder /app/produit-service/target/*.jar app.jar

EXPOSE 8083

ENTRYPOINT ["java", "-jar", "app.jar"]
