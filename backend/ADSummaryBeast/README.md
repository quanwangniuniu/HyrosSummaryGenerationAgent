# ADSummaryBeast Backend

A Spring Boot application for AI report summary generation.

## Prerequisites

- Java 8 or higher
- Gradle 7.0 or higher (or use the included Gradle wrapper)

## Project Structure

```
src/main/java/com/adsummarybeast/adsummarybeast/
├── controller/     # REST controllers
├── service/        # Business logic
├── repository/     # Database access (placeholder)
├── model/          # Data models/entities
└── AdSummaryBeastApplication.java  # Main application class
```

## Building the Application

### Using Gradle Wrapper (Recommended)

```bash
# Build the application
./gradlew build

# Run the application
./gradlew bootRun
```

### Using Local Gradle

```bash
# Build the application
gradle build

# Run the application
gradle bootRun
```

## Running the Application

1. **Build the project:**
   ```bash
   ./gradlew build
   ```

2. **Run the application:**
   ```bash
   ./gradlew bootRun
   ```

3. **Access the application:**
   - Health endpoint: http://localhost:8080/api/health
   - Application will be available at: http://localhost:8080

## API Endpoints

### Health Check
- **GET** `/api/health`
- **Response:** `{"status": "ok"}`

## Docker Support

### Building Docker Image
```bash
./gradlew build
docker build -t adsummarybeast-backend .
```

### Running with Docker
```bash
docker run -p 8080:8080 adsummarybeast-backend
```

## Configuration

The application uses `application.yml` for configuration. Key settings:

- **Server Port:** 8080
- **Application Name:** ADSummaryBeast
- **Active Profile:** dev

## Development

### Adding New Endpoints

1. Create a new controller in the `controller` package
2. Add business logic in the `service` package
3. Create data models in the `model` package
4. Add repository interfaces in the `repository` package (when database integration is needed)

### Testing

```bash
# Run tests
./gradlew test

# Run tests with coverage
./gradlew test jacocoTestReport
```

## Troubleshooting

- **Port already in use:** Change the port in `application.yml` or kill the process using port 8080
- **Build failures:** Ensure Java 17+ is installed and JAVA_HOME is set correctly
- **Docker issues:** Ensure Docker is running and you have sufficient permissions

## Next Steps

- [ ] Add database integration
- [ ] Implement authentication and authorization
- [ ] Add more API endpoints
- [ ] Configure CORS for frontend integration
- [ ] Add comprehensive test coverage 