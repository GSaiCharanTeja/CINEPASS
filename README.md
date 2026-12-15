# 🎬 CinePass – High-Concurrency Entertainment Ticketing & Seat Allocation Engine

A backend-only, microservices-based movie ticket booking system developed using **Java 17 and Spring Boot**.

CinePass was built to explore real-world backend engineering concepts, including microservices architecture, service discovery, centralized API routing, JWT authentication, database integration, and seat allocation.

## 🏗️ Architecture

CinePass consists of independently developed Spring Boot microservices:

| Component | Responsibility |
|---|---|
| Eureka Server | Microservice registration and discovery |
| API Gateway | Centralized API routing |
| User Service | User management and authentication |
| Movie Service | Movie management |
| Show Service | Movie show management |
| Booking Service | Seat initialization and ticket booking |

## 🛠️ Technology Stack

- **Language:** Java 17
- **Framework:** Spring Boot
- **Microservices:** Spring Cloud
- **Service Discovery:** Netflix Eureka
- **API Gateway:** Spring Cloud Gateway
- **Security:** Spring Security, JWT
- **Database:** PostgreSQL
- **Containerization:** Docker
- **API Documentation:** Swagger UI / OpenAPI
- **Build Tool:** Maven

## ✨ Key Features

- Microservices architecture with independent business services.
- Centralized request routing through API Gateway.
- Service registration and discovery using Eureka.
- JWT-based authentication and authorization.
- User registration and login.
- Movie and show management.
- Seat initialization and availability checking.
- Booking functionality.
- Duplicate seat booking rejection.
- RESTful API development and documentation.
- Docker-based containerization of backend services.

## 🌐 Live Deployment

### API Gateway

Centralized entry point:

https://cinepass-api-gateway-oih2.onrender.com

### Swagger API Documentation

Explore the individual service APIs:

| Service | Documentation |
|---|---|
| Show Service | [Swagger UI](https://cinepassshowservice.onrender.com/swagger-ui/index.html#/) |
| User Service | [Swagger UI](https://cinepass-nr5h.onrender.com/swagger-ui/index.html) |
| Booking Service | [Swagger UI](https://cinepassmoviebookingservice.onrender.com/swagger-ui/index.html) |
| API Gateway | [Swagger UI](https://cinepass-api-gateway-oih2.onrender.com/swagger-ui/index.html) |
| Movie Service | [Swagger UI](https://cinepassmovieservice.onrender.com/swagger-ui/index.html) |

## 📸 Project Screenshots

### Postman API Testing

**Movie API – 200 OK**

![Movie API](<screenshots/download (10).png>)

**Show API – 200 OK**

![Show API](<screenshots/download (9).png>)

**Booking API – 200 OK**

![Booking API](<screenshots/download (8).png>)

### Swagger API Documentation

**Movie Service**

![Movie Service](<screenshots/download (4).png>)

**Booking Service**

![Booking Service](<screenshots/download (3).png>)

**User Service**

![User Service](<screenshots/download (2).png>)

**Show Service**

![Show Service](<screenshots/download (1).png>)

## ⚙️ Running Locally

### Prerequisites

- Java 17
- Maven
- PostgreSQL
- Docker (optional)

### Setup

1. Clone the repository:

```bash
git clone https://github.com/GSaiCharanTeja/CINEPASS.git
```

2. Open the project in Spring Tool Suite or your preferred Java IDE.

3. Configure PostgreSQL database connections in the respective service configuration files.

4. Start the Eureka Server.

5. Start the User, Movie, Show, and Booking services.

6. Start the API Gateway.

7. Access the service APIs through the gateway or their respective Swagger UI pages.

## 🧪 API Testing

The REST APIs were explored and tested using Swagger UI and Postman.

Testing includes authentication, movie management, show management, and booking operations.

## 📚 Key Learnings

Developing CinePass helped me gain practical experience in:

- Designing microservices-based backend applications.
- Building REST APIs using Spring Boot.
- Understanding service discovery and API Gateway communication.
- Implementing JWT authentication and authorization.
- Integrating PostgreSQL with Spring Boot.
- Handling duplicate seat booking scenarios.
- Containerizing services using Docker.
- Debugging and testing distributed applications.

## 👨‍💻 Developer

**Sai Charan Teja Gavidi**

GitHub: https://github.com/GSaiCharanTeja

Project: https://github.com/GSaiCharanTeja/CINEPASS

---

⭐ If you find this project interesting, consider giving the repository a star!
