# URL Shortener API

A modern, simple, and scalable URL shortening service built with **Java 17**, **Spring Boot 3**, and **MongoDB**.

## Overview
This service accepts a long URL, hashes it, and converts it into a unique, compact Base62 short code (7 characters length). The mapping is stored in MongoDB. When a client visits the short URL, the service smoothly redirects them to the original destination via an HTTP 302 Found response, while independently tracking the click count.

## Technologies Used
- **Java 17**
- **Spring Boot 3.2.x** (Web, Data MongoDB, Validation)
- **MongoDB** (NoSQL Database for fast and flexible document storage)
- **Lombok** (Boilerplate reduction)
- **SpringDoc OpenAPI** (Swagger UI for API documentation)
- **Maven** (Dependency management)

## Features
- **Shorten URL:** Convert any valid long URL into a 7-character short link.
- **Redirection:** Fast HTTP 302 redirection to the original URL.
- **Analytics:** Tracks how many times a short link has been clicked.
- **History:** Browse all previously shortened URLs and their respective click counts.
- **API Documentation:** Interactive Swagger UI for testing and exploring endpoints.
- **Collision Handling:** Salt-based resolution when MD5/Base62 hash collisions occur.

---

## Prerequisites
Before running the application, ensure you have the following installed:
- [Java 17](https://jdk.java.net/17/) or higher
- [Maven 3.8+](https://maven.apache.org/download.cgi)
- **MongoDB** running locally on port `27017`
  - *Using Docker:* `docker run -d -p 27017:27017 --name mongodb mongo:latest`

---

## Running the Application

1. **Clone the repository / Navigate to the project folder:**
   ```bash
   cd url_shortener
   ```

2. **Build the project:**
   ```bash
   mvn clean install
   ```

3. **Run the Spring Boot server:**
   ```bash
   mvn spring-boot:run
   ```
   *(Alternatively, run the built JAR: `java -jar target/url_shortener-0.0.1-SNAPSHOT.jar`)*

By default, the server will start on port `8080`.

---

## API Documentation (Swagger UI)
Once the server is running, you can explore the interactive API documentation and test the endpoints directly from your browser by navigating to:
👉 **[http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)**

---

## API Endpoints Reference

### 1. Shorten a URL
* **URL:** `/api/shorten`
* **Method:** `POST`
* **Headers:** `Content-Type: application/json`
* **Body Request:**
  ```json
  {
    "url": "https://www.google.com/search?q=spring+boot+mongodb"
  }
  ```
* **Success Response (201 Created):**
  ```json
  {
    "shortUrl": "http://localhost:8080/uQ3MvY8",
    "originalUrl": "https://www.google.com/search?q=spring+boot+mongodb",
    "shortCode": "uQ3MvY8"
  }
  ```

### 2. Redirect to Original URL
* **URL:** `/{shortCode}` (e.g., `/uQ3MvY8`)
* **Method:** `GET`
* **Response:** Generates an **HTTP 302 Found** directing the browser to the original mapping. *(Note: This automatically increments the `clickCount` by 1).*

### 3. Get URL History
* **URL:** `/api/history`
* **Method:** `GET`
* **Success Response (200 OK):**
  ```json
  [
    {
      "id": "65e23a41...",
      "shortCode": "uQ3MvY8",
      "originalUrl": "https://www.google.com/search?q=spring+boot+mongodb",
      "createdAt": "2026-03-08T17:54:12.35",
      "clickCount": 1
    }
  ]
  ```

---

## Project Structure
```text
src/main/java/com/urlshortener/
├── controller/
│   └── UrlShortenerController.java   // Exposes REST APIs
├── dto/
│   ├── ShortenRequest.java           // Input payload validation
│   └── ShortenResponse.java          // Output formatting
├── exception/
│   ├── GlobalExceptionHandler.java   // Error formatting (e.g., 400, 404)
│   └── UrlNotFoundException.java     // Custom application exception
├── model/
│   └── UrlMapping.java               // MongoDB Document Entity
├── repository/
│   └── UrlMappingRepository.java     // Spring Data MongoRepository
├── service/
│   └── UrlShortenerService.java      // Core business logic and DB interactions
└── util/
    └── HashUtils.java                // MD5 -> Base62 short code generator
```

## Error Handling
The API responds with consistent JSON formats detailing exactly what went wrong if an error mapping or validation constraint fails (e.g., empty URL payload, invalid URL format, non-existent short-code).

*Example 404 Error (`UrlNotFoundException`):*
```json
{
  "timestamp": "2026-03-08T18:00:20.100",
  "status": 404,
  "error": "Not Found",
  "message": "URL not found for short code: abc1234"
}
```
