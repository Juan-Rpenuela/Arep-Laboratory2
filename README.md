# Arep-Laboratory2
Web Framework Development for REST Services and Static File Management


## Features

### Core Functionality
- **REST Services with Lambda Functions**: Define REST endpoints using intuitive lambda expressions
- **Query Parameter Extraction**: Easy access to URL query parameters within service implementations
- **Static File Management**: Configurable location for static resources (HTML, CSS, JS, images)
- **Automatic MIME Type Detection**: Proper content-type headers for different file types
- **Binary File Support**: Correct handling of images and other binary content

## Architecture

### System Design

The framework follows a modular architecture with clear separation of concerns:

```
┌─────────────────┐
│   HttpServer    │
│                 │
│ - Route mapping │
│ - Static files  │
│ - Socket mgmt   │
└───────┬─────────┘
        │ usa
 ┌──────▼─────────┐       ┌─────────────────┐
 │  HttpRequest   │       │  HttpResponse   │
 │                │       │                 │
 │ - Query params │       │ - Status codes  │
 │ - URI parsing  │       │ - Headers       │
 │                │       │ - Body content  │
 └────────┬───────┘       └────────┬────────┘
          │ usa                   │ usa
          └──────────────┬────────┘
                         │
             ┌───────────▼───────────┐
             │        Service        │
             │     (Interface)       │
             │                       │
             │ - Lambda functions    │
             └───────────────────────┘

```

### Key Components

1. **HttpServer**: Main server class that handles socket connections, request routing, and response delivery
2. **HttpRequest**: Encapsulates incoming HTTP requests and provides query parameter access
3. **HttpResponse**: Manages HTTP response construction with status codes, headers, and body content
4. **Service**: Interface for defining REST endpoints using lambda functions
5. **WebApplication**: Example application demonstrating framework usage

### Request Flow

1. Client sends HTTP request to server
2. HttpServer parses request and creates HttpRequest object
3. Server checks if route is registered as a REST service
4. If registered: executes lambda function, builds response
5. If not registered: checks for static file, serves if exists
6. Sends appropriate HTTP response to client

## Installation and Setup

### Prerequisites
- Java 8 or higher
- Maven 3.6 or higher
- Git

### Installation Steps

1. **Clone the repository**
   ```bash
   git clone https://github.com/Juan-Rpenuela/Arep-Laboratory2.git
   cd Arep-Laboratory2
   ```

2. **Compile the project**
   ```bash
   mvn clean package
   ```

3. **Run the application**
   ```bash
   mvn exec:java -Dexec.mainClass="edu.escuelaing.arep.app.WebApplication"
   ```

4. **Access the application**
   - Open your browser and navigate to: `http://localhost:35000`
   - Try the REST endpoints:
     - `http://localhost:35000/app/hello?name=YourName`
     - `http://localhost:35000/pi`
   - Access static files: `http://localhost:35000/index.html`

## Usage Examples

### Basic Framework Usage

```java
public class WebApplication {
    public static void main(String[] args) throws IOException, URISyntaxException {
        // Configure static files location
        staticfiles("./resources");
        
        //REST services using lambda functions
        get("/app/hello", (req, res) -> {
            res.setBody("Hello " + req.getValue("name"));
        });
        
        get("/pi", (req, res) -> {
            res.setBody(String.valueOf(Math.PI));
        });
        
        //file serving endpoints
        get("/index.html", (req, res) -> {
            res.setFile("index.html");
        });
        
        // Start the server
        startServer(args);
    }
}
```

### REST Service Examples

1. **Simple greeting service**
   ```java
   get("/hello", (req, res) -> {
       res.setBody("Hello World!");
   });
   ```

2. **Service with query parameters**
   ```java
   get("/greet", (req, res) -> {
       String name = req.getValue("name");
       res.setBody("Hello " + name + "!");
   });
   ```

3. **JSON response service**
   ```java
   get("/user", (req, res) -> {
       res.setContentType("application/json");
       res.setBody("{\"name\":\"John\", \"age\":30}");
   });
   ```

4. **File serving service**
   ```java
   get("/document", (req, res) -> {
       res.setFile("document.pdf");
   });
   ```

## Testing

### Test Evidence

The framework has been tested with the following scenarios:

1. **REST Service Testing**
   - ✅ GET `/app/hello?name=Pedro` - Returns personalized greeting
   - ✅ GET `/pi` - Returns mathematical constant π
   - ✅ Query parameter extraction working correctly

2. **Static File Testing**
   - ✅ HTML files served correctly with proper MIME type
   - ✅ CSS files loaded and applied to HTML pages
   - ✅ JavaScript files executed in browser
   - ✅ Images (JPG, PNG) displayed correctly
   - ✅ Automatic static file discovery working

### Running Tests

```bash
# Run tests
mvn test
```

## API Reference

### Core Methods

#### `staticfiles(String path)`
Configures the directory where static files are located.
- **Parameters**: `path` - Relative path to static files directory
- **Example**: `staticfiles("./resources")`

#### `get(String route, Service service)`
Registers a REST endpoint with a lambda function.
- **Parameters**: 
  - `route` - URL path for the endpoint
  - `service` - Lambda function implementing the service logic
- **Example**: `get("/api/users", (req, res) -> { /* logic */ })`

### HttpRequest Methods

#### `getValue(String paramName)`
Extracts query parameter value from the request URL.
- **Parameters**: `paramName` - Name of the query parameter
- **Returns**: String value of the parameter
- **Example**: `req.getValue("name")` for URL `?name=John`

### HttpResponse Methods

#### `setBody(String body)`
Sets the response body content.

#### `setStatus(int code, String message)`
Sets the HTTP status code and message.

#### `setContentType(String type)`
Sets the Content-Type header.

#### `setFile(String filePath)`
Marks the response to serve a static file.

## Project Structure

```
src/
├── main/
│   └── java/
│       └── edu/escuelaing/arep/app/
│           ├── HttpServer.java      # Main server implementation
│           ├── HttpRequest.java     # Request handling
│           ├── HttpResponse.java    # Response management
│           ├── Service.java         # Service interface
│           └── WebApplication.java  # Example application
├── test/
│   └── java/
│       └── edu/escuelaing/arep/app/
│           └── WebApplicationTest.java
└── resources/                       # Static files
    ├── index.html
    ├── styles.css
    ├── app.js
    └── ballena.jpg
```

## Author

**Juan Rpenuela** - [GitHub](https://github.com/Juan-Rpenuela)


