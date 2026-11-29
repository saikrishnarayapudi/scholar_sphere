
# Build stage
FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /workspace
COPY . .

RUN mvn -B -pl auth-service -am clean package -DskipTests

# Runtime stage
FROM eclipse-temurin:17-jre

WORKDIR /app
COPY --from=build /workspace/auth-service/target/*.jar app.jar

ENTRYPOINT ["java", "-jar", "app.jar"]
