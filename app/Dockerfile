FROM openjdk:8-jre-slim

LABEL maintainer="MMS Aggregator"
LABEL description="MMS Aggregator Panel for managing multi-carrier MM7 messaging"

# Set working directory
WORKDIR /app

# Copy the JAR file
COPY target/mms-aggregator-panel-1.0.0.jar app.jar

# Environment variables for aggregator configuration
ENV SERVER_PORT=8081
ENV SPRING_PROFILES_ACTIVE=default

# Expose port
EXPOSE 8081

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD curl -f http://localhost:${SERVER_PORT}/actuator/health || exit 1

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]

# Allow runtime configuration
CMD ["--server.port=${SERVER_PORT}"]
