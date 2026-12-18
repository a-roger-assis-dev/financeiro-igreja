# Imagem unica da aplicacao: backend Spring Boot (Java 21) com o frontend
# Angular ja compilado dentro do jar (igreja-backend/src/main/resources/static).
# Uso com banco externo (defina DB_URL/DB_USERNAME/DB_PASSWORD):
#   docker build -t igreja-financeiro .
#   docker run -p 8080:8080 -e DB_URL=jdbc:mysql://SEU_HOST:3306/igreja_db -e DB_USERNAME=... -e DB_PASSWORD=... igreja-financeiro
# Uso completo (app + MySQL zerado) na outra maquina: docker compose up --build -d

FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY igreja-backend/pom.xml .
RUN mvn -q -DskipTests dependency:go-offline || true
COPY igreja-backend/src ./src
RUN mvn -q -DskipTests package

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/target/igreja-financeiro-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
