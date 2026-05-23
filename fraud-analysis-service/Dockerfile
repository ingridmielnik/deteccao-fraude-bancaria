FROM eclipse-temurin:25-jdk-alpine AS build
WORKDIR /workspace
COPY pom.xml ./pom.xml
COPY transaction-service/pom.xml ./transaction-service/pom.xml
COPY fraud-analysis-service/pom.xml ./fraud-analysis-service/pom.xml
COPY notification-service/pom.xml ./notification-service/pom.xml
RUN apk add --no-cache maven
RUN mvn dependency:go-offline -pl fraud-analysis-service -am -q 2>/dev/null || true
COPY fraud-analysis-service/src ./fraud-analysis-service/src
RUN mvn package -pl fraud-analysis-service -am -DskipTests -q

FROM eclipse-temurin:25-jre-alpine
WORKDIR /app
RUN addgroup -S finguard && adduser -S finguard -G finguard
COPY --from=build /workspace/fraud-analysis-service/target/*.jar app.jar
USER finguard
EXPOSE 8082
ENTRYPOINT ["java", "-XX:+UseZGC", "-XX:MaxRAMPercentage=75.0", "-jar", "app.jar"]
