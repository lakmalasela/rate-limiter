# Rate Limiter Service

This project is a simple **Rate Limiter implementation in Spring Boot** that demonstrates two rate-limiting algorithms:

* Fixed Window Counter
* Token Bucket

It also includes a REST API and unit/concurrency tests.

---

# Features

* Per-user rate limiting (based on request header `X-User-Id`)
* Two algorithms:

  * Fixed Window Counter
  * Token Bucket
* Thread-safe implementation
* REST API with HTTP 429 handling
* Unit and concurrency tests

---

#  Project Structure

```
src/main/java/com/assignment/RateLimiterApplication/
 ├── controller
 ├── service
 └── limiter
```

---

#  Technologies Used

* Java 17+
* Spring Boot
* Maven
* JUnit 5

---

#  Setup & Installation

## 1. Clone the repository

```bash
git clone <your-repo-url>
cd rate-limiter
```

---

## 2. Build the project

```bash
mvn clean install
```

---

## 3. Run the application

```bash
mvn spring-boot:run
```

---

## 4. Default server configuration

The application runs on:

```
http://localhost:8080
```

If port is busy, change in:

```
src/main/resources/application.properties
```

```properties
server.port=8081
```

---

#  API Usage

## Endpoint

```
GET /api/hello
```

## Headers

| Key       | Value               |
| --------- | ------------------- |
| X-User-Id | any user identifier |

---

## Example Request

```bash
curl -i http://localhost:8080/api/hello \
-H "X-User-Id: alice"
```

---

## Example Response (Allowed)

```http
HTTP/1.1 200 OK

Hello alice
```

---

## Example Response (Rate Limited)

```http
HTTP/1.1 429 Too Many Requests
Retry-After: 10

Too Many Requests
```

---

#  Running Tests

## Run all tests

```bash
mvn test
```

## Includes:

* Unit tests for rate limiting logic
* Concurrency test with multiple threads

---

#  Design Overview

## Algorithms Implemented

### 1. Fixed Window Counter

* Counts requests within a fixed time window
* Resets after window expires
* Simple but may allow burst traffic at boundaries

### 2. Token Bucket

* Tokens refill over time
* Each request consumes one token
* Handles bursts more efficiently

---

## Concurrency Handling

* Used `ConcurrentHashMap` for per-user storage
* Used `synchronized` blocks per key to ensure thread safety
* Avoided global locks to maintain scalability

---

## Scalability Notes

* Current implementation is in-memory
* Not suitable for multi-instance deployment
* For production, a distributed store like Redis is required

---

#  Limitations

* No distributed support
* No eviction policy for inactive users
* Hardcoded rate limits
* No observability/metrics

---

#  Future Improvements

If more time is available:

* Add Redis-based distributed rate limiter
* Add Sliding Window algorithm
* Add Prometheus metrics
* Add dynamic configuration per user/API key
* Add cache eviction for memory optimization

