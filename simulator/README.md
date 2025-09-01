# MM7 Carrier Simulator

A comprehensive MM7 protocol carrier simulator for testing MMS aggregator functionality. This simulator can receive MM7 SOAP messages, parse multimedia content, and provide a web-based dashboard for monitoring received messages.

## Features

- **MM7 Protocol Support**: Full compliance with 3GPP MM7 specification
- **Media Handling**: Supports images, videos, audio files, and text content
- **Web Dashboard**: Real-time view of received messages with media previews
- **Connection Monitoring**: Track active aggregator connections
- **Multiple Instances**: Docker support for running multiple carrier simulators
- **RESTful API**: Programmatic access to messages and statistics

## Quick Start

### Running Single Instance

1. **Build the application**:
```bash
mvn clean package
```

2. **Run the simulator**:
```bash
java -jar target/mm7-simulator-1.0-SNAPSHOT.jar
```

3. **Access the web dashboard**:
   - Open http://localhost:8080 in your browser
   - The MM7 endpoint will be available at http://localhost:8080/mm7

### Running Multiple Instances with Docker

1. **Build and start all simulators**:
```bash
docker-compose up --build
```

2. **Access different carrier simulators**:
   - Carrier 1: http://localhost:8080 (CARRIER001)
   - Carrier 2: http://localhost:8081 (CARRIER002)  
   - Carrier 3: http://localhost:8082 (CARRIER003)

### Custom Configuration

You can customize each carrier instance using environment variables:

```bash
# Custom port and carrier details
SERVER_PORT=8090 \
CARRIER_ID=CUSTOM_CARRIER \
CARRIER_NAME="My Custom Carrier" \
CARRIER_DESCRIPTION="Custom MM7 Simulator" \
java -jar target/mm7-simulator-1.0-SNAPSHOT.jar
```

## MM7 Protocol Support

### Supported Message Types
- **SubmitReq**: Receive MMS messages from aggregators
- **SubmitRsp**: Automatically respond with success/failure status
- **DeliverReq**: (Future enhancement)
- **DeliveryReportReq**: (Future enhancement)

### Supported Content Types
- **Text**: Plain text and UTF-8 encoded content
- **Images**: JPEG, PNG, GIF
- **Video**: MP4, 3GP, AVI
- **Audio**: MP3, WAV, AAC
- **Binary**: Any other content types

### SOAP Message Format
The simulator expects standard MM7 SOAP messages:

```xml
<soap:Envelope xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/">
  <soap:Body>
    <SubmitReq xmlns="http://www.3gpp.org/ftp/Specs/archive/23_series/23.140/schema/REL-6-MM7-1-4">
      <MM7Version>6.8.0</MM7Version>
      <SenderIdentification>
        <VASPID>AGGREGATOR_001</VASPID>
        <VASID>SERVICE_001</VASID>
      </SenderIdentification>
      <Recipients>
        <To>
          <Number>+1234567890</Number>
        </To>
      </Recipients>
      <Subject>Test MMS</Subject>
      <Content>
        <!-- Multipart content here -->
      </Content>
    </SubmitReq>
  </soap:Body>
</soap:Envelope>
```

## Web Dashboard Features

### Main Dashboard (/)
- **Carrier Configuration**: Display carrier ID, name, and MM7 endpoint
- **Statistics**: Total messages, active connections, media files count
- **Active Connections**: List of connected aggregators with IP addresses
- **Recent Messages**: Latest received messages with media previews

### Messages View (/messages)
- **Detailed Message List**: All received messages with full content
- **Media Previews**: Thumbnail images and file type indicators
- **Message Details**: Full SOAP message information
- **Media Downloads**: Direct download links for attached files

## API Endpoints

### MM7 Protocol
- `POST /mm7` - MM7 SOAP message endpoint

### Web Interface
- `GET /` - Main dashboard
- `GET /messages` - Messages list view

### REST API
- `GET /api/messages` - JSON list of all messages
- `GET /api/connections` - JSON list of active connections  
- `GET /api/stats` - Statistics summary
- `POST /api/clear-messages` - Clear all stored messages
- `GET /media/{messageId}/{fileName}` - Download media files

### Health Check
- `GET /actuator/health` - Application health status

## Configuration

### Application Properties
```properties
# Server Configuration
server.port=8080

# Carrier Configuration  
carrier.id=CARRIER001
carrier.name=Test Carrier
carrier.description=MM7 Carrier Simulator Instance

# File Upload Limits
spring.servlet.multipart.max-file-size=50MB
spring.servlet.multipart.max-request-size=50MB
```

### Docker Environment Variables
- `SERVER_PORT` - Port number for the simulator
- `CARRIER_ID` - Unique carrier identifier
- `CARRIER_NAME` - Human-readable carrier name
- `CARRIER_DESCRIPTION` - Carrier description

## Development

### Prerequisites
- Java 8 or higher
- Maven 3.6+
- Spring Boot 2.7.18

### Project Structure
```
simulator/
├── src/main/java/com/mm7/simulator/
│   ├── MM7SimulatorApplication.java      # Main application class
│   ├── controller/
│   │   ├── MM7Controller.java           # MM7 SOAP endpoint
│   │   └── WebController.java           # Web interface
│   ├── service/
│   │   ├── MM7ParserService.java        # SOAP message parsing
│   │   └── SimulatorService.java        # Message storage
│   └── model/
│       ├── ReceivedMessage.java         # Message data model
│       ├── AggregatorConnection.java    # Connection tracking
│       └── CarrierConfig.java           # Carrier configuration
├── src/main/resources/
│   ├── templates/                       # Thymeleaf templates
│   └── application.properties           # Configuration
├── Dockerfile                           # Docker image definition
└── docker-compose.yml                  # Multi-instance deployment
```

### Building
```bash
# Build JAR file
mvn clean package

# Build Docker image
docker build -t mm7-simulator .

# Run tests
mvn test
```

## Integration with MMS Aggregator

### Aggregator Configuration
Configure your MMS aggregator to send MM7 messages to the simulator endpoints:

```java
// Example aggregator configuration
CarrierConfig carrier1 = new CarrierConfig();
carrier1.setName("Test Carrier 1");
carrier1.setMm7Endpoint("http://localhost:8080/mm7");
carrier1.setUsername("carrier1");
carrier1.setPassword("password123");
```

### Message Flow
1. **Aggregator** sends SubmitReq SOAP message to `/mm7` endpoint
2. **Simulator** parses the message and extracts content
3. **Simulator** stores message with media files
4. **Simulator** returns SubmitRsp with success status
5. **Dashboard** displays the received message in real-time

## Troubleshooting

### Common Issues

**Connection Refused**
- Verify the simulator is running on the correct port
- Check firewall settings
- Ensure the aggregator is pointing to the correct endpoint

**Media Files Not Displaying**
- Check file size limits in application.properties
- Verify content-type headers are set correctly
- Ensure the media endpoint `/media/{messageId}/{fileName}` is accessible

**SOAP Parsing Errors**
- Validate XML structure of MM7 messages
- Check namespace declarations
- Review the application logs for detailed error messages

### Logging
Enable debug logging to troubleshoot issues:

```properties
logging.level.com.mm7.simulator=DEBUG
```

## Future Enhancements

- **DeliverReq Support**: Send messages from carrier to aggregator
- **Delivery Reports**: Track message delivery status
- **Database Storage**: Persistent message storage
- **Authentication**: Security for MM7 endpoints
- **Load Testing**: Performance testing utilities
- **Message Templates**: Predefined test messages

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Support

For questions or issues, please create an issue in the project repository or contact the development team.
