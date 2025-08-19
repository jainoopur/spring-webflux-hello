# Spring WebFlux Hello World Application

A reactive Spring Boot application built with WebFlux, Kotlin, and Redis that provides a simple hello world service.

## Features

- **Reactive Programming**: Built with Spring WebFlux for non-blocking I/O
- **Redis Integration**: Stores user data in Redis with automatic expiration
- **User Tracking**: Checks if users exist and creates entries for new users
- **RESTful API**: Simple POST endpoint for greeting users

## Prerequisites

- Java 17 or higher
- Redis server running on localhost:6379
- Gradle (included via wrapper)

## Getting Started

### 1. Start Redis Server

Make sure Redis is running on your local machine:

```bash
# On macOS with Homebrew
brew services start redis

# On Ubuntu/Debian
sudo systemctl start redis-server

# Or run Redis in Docker
docker run -d -p 6379:6379 redis:alpine
```

### 2. Build and Run the Application

```bash
# Navigate to the project directory
cd spring-webflux-hello

# Build the application
./gradlew build

# Run the application
./gradlew bootRun
```

The application will start on `http://localhost:8080`

## API Endpoints

### POST /hello

Send a greeting request with user name and message.

**Request:**
```bash
curl -X POST http://localhost:8080/hello \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John",
    "message": "Hello from John!"
  }'
```

**Response:**
```json
{
  "response": "Hello John!"
}
```

**Behavior:**
- If the user doesn't exist in Redis, a new entry is created
- If the user exists, their message is updated
- User data expires after 24 hours

### GET /health

Health check endpoint.

**Request:**
```bash
curl http://localhost:8080/health
```

**Response:**
```json
{
  "status": "UP",
  "service": "Spring WebFlux Hello World"
}
```

### GET /

Root endpoint with welcome message.

**Request:**
```bash
curl http://localhost:8080/
```

**Response:**
```
Spring WebFlux Hello World Application is running!
```

## Redis Data Structure

The application stores data in Redis with the following keys:

- `user:{name}`: Indicates user existence (value: "true")
- `user:{name}:message`: Stores the user's latest message

Both keys have a TTL of 24 hours.

## Development

### Project Structure

```
src/
├── main/
│   ├── kotlin/com/example/hello/
│   │   ├── HelloApplication.kt          # Main application class
│   │   ├── config/
│   │   │   ├── RedisConfig.kt          # Redis configuration
│   │   │   └── RouterConfig.kt         # Route definitions
│   │   ├── handler/
│   │   │   └── HelloHandler.kt         # Request handlers
│   │   └── model/
│   │       └── UserMessage.kt          # Data models
│   └── resources/
│       └── application.yml             # Application configuration
└── test/
    └── kotlin/                         # Test files
```

### Configuration

The application can be configured via `application.yml`:

```yaml
spring:
  data:
    redis:
      host: localhost
      port: 6379
      timeout: 2000ms
      connect-timeout: 2000ms

server:
  port: 8080
```

## Testing

Run the tests with:

```bash
./gradlew test
```

## Technologies Used

- **Spring Boot 3.2.0**: Application framework
- **Spring WebFlux**: Reactive web framework
- **Spring Data Redis Reactive**: Reactive Redis integration
- **Kotlin**: Programming language
- **Gradle**: Build tool
- **Redis**: In-memory data store