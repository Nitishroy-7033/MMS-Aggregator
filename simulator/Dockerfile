FROM openjdk:8-jre-slim

LABEL maintainer="MM7 Simulator"
LABEL description="MM7 Carrier Simulator for testing MMS aggregator connectivity"

# Set working directory
WORKDIR /app

# Copy the JAR file
COPY target/mm7-carrier-simulator-1.0.0.jar app.jar

# Environment variables for carrier configuration
ENV SERVER_PORT=8080
ENV CARRIER_ID=CARRIER001
ENV CARRIER_NAME="Test Carrier"
ENV CARRIER_DESCRIPTION="MM7 Carrier Simulator Instance"

# Expose port
EXPOSE 8080

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD curl -f http://localhost:${SERVER_PORT}/actuator/health || exit 1

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]

# Allow runtime configuration
CMD ["--server.port=${SERVER_PORT}", \
     "--carrier.id=${CARRIER_ID}", \
     "--carrier.name=${CARRIER_NAME}", \
     "--carrier.description=${CARRIER_DESCRIPTION}"]
