FROM maven:3.8.5-openjdk-17 AS build
WORKDIR /app

# Copy pom.xml and download dependencies (cache friendly)
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy source code and build JAR
COPY src ./src
RUN mvn clean package -DskipTests

# ==============================
# Stage 2: Run JAR
# ==============================
FROM openjdk:17-slim
WORKDIR /app

# Copy only built JAR from previous stage
COPY --from=build /app/target/moneymanagersystem-0.0.1-SNAPSHOT.jar moneymanagersystem-0.0.1-SNAPSHOT.jar

# Expose Spring Boot default port
EXPOSE 8081

# Run Spring Boot application
ENTRYPOINT ["java", "-jar", "moneymanagersystem-0.0.1-SNAPSHOT.jar"]