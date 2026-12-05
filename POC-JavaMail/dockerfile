# Etapa 1: compilar o servico de e-mail (Spring Boot)
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /app

COPY pom.xml .
RUN mvn -q dependency:go-offline

COPY src ./src
RUN mvn -q clean package -DskipTests

# Etapa 2: executar
FROM eclipse-temurin:21-jre

WORKDIR /app

# Usuario sem privilegios
RUN useradd --system --no-create-home growthmap
USER growthmap

COPY --from=build /app/target/email-service.jar ./app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
