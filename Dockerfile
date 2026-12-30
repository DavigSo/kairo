FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src ./src
RUN mvn -q -B -DskipTests package

FROM eclipse-temurin:21-jre-alpine
RUN addgroup -S kairo && adduser -S kairo -G kairo
WORKDIR /app
COPY --from=build /app/target/kairo-api-*.jar app.jar
USER kairo
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
