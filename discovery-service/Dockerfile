# Étape 1 : Compilation avec Maven et JDK 17
FROM maven:3.9.6-eclipse-temurin-17-alpine AS builder
WORKDIR /app

# Installer le POM parent en local (-N = sans tenter de résoudre les autres modules)
COPY pom.xml .
RUN mvn -N install -DskipTests

# Télécharger les dépendances du module (optimise le cache Docker)
COPY discovery-service/pom.xml discovery-service/
RUN mvn -f discovery-service/pom.xml dependency:go-offline -B

# Copier le code source et générer le JAR exécutable
COPY discovery-service/src discovery-service/src
RUN mvn -f discovery-service/pom.xml clean package -DskipTests

# Étape 2 : Image d'exécution légère avec JRE 17 uniquement
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Copier le JAR généré depuis l'étape builder
COPY --from=builder /app/discovery-service/target/*.jar app.jar

EXPOSE 8761

ENTRYPOINT ["java", "-jar", "app.jar"]
