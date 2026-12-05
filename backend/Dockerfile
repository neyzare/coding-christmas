# Contexte de build : la racine du monorepo (le jar embarque puzzles/)
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /src
COPY backend/pom.xml backend/pom.xml
RUN mvn -q -f backend/pom.xml dependency:go-offline
COPY backend/src backend/src
COPY puzzles puzzles
RUN mvn -q -f backend/pom.xml -DskipTests package

FROM eclipse-temurin:21-jre
RUN useradd --system --no-create-home atelier
COPY --from=build /src/backend/target/backend-1.0.0.jar /app/app.jar
USER atelier
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
