# Development stage
FROM openjdk:8-jdk-slim as development
WORKDIR /app

# Install font libraries and dependencies for JFreeChart
RUN apt-get update && \
    apt-get install -y \
    libfreetype6 \
    libfontconfig1 \
    && rm -rf /var/lib/apt/lists/*

# Copy gradle files
COPY gradlew ./
COPY gradle ./gradle
COPY build.gradle ./
COPY settings.gradle ./

# Make gradlew executable
RUN chmod +x ./gradlew

# Copy source code
COPY src ./src

EXPOSE 8080
CMD ["./gradlew", "bootRun"]

# Production stage
FROM openjdk:8-jdk-slim as production
WORKDIR /app

# Install font libraries and dependencies for JFreeChart
RUN apt-get update && \
    apt-get install -y \
    libfreetype6 \
    libfontconfig1 \
    && rm -rf /var/lib/apt/lists/*

# Copy gradle files
COPY gradlew ./
COPY gradle ./gradle
COPY build.gradle ./
COPY settings.gradle ./

# Make gradlew executable
RUN chmod +x ./gradlew

# Copy source code
COPY src ./src

# Build the application
RUN ./gradlew build -x test

# Copy the built JAR file
COPY build/libs/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"] 