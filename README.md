# Mastercard Fraud Detection & Case Management System

A comprehensive, enterprise-grade fraud detection and case management platform built with Spring Boot, React, and modern microservices architecture.

## 🚀 Features

- **Real-Time Fraud Detection**: Kafka-based event streaming for real-time fraud analysis
- **Case Management**: Complete workflow for fraud case tracking and resolution
- **RESTful APIs**: Comprehensive REST API with Swagger documentation
- **GraphQL Support**: Flexible GraphQL API for efficient data fetching
- **Security**: OAuth 2.0 / OIDC authentication and authorization
- **Caching**: Redis-based caching for improved performance
- **Multi-Database**: PostgreSQL for relational data, MongoDB for unstructured data
- **Modern Java**: Java 21 with pattern matching, virtual threads, and switch expressions
- **Frontend**: React 17 with Bootstrap for responsive UI
- **Testing**: JUnit, Cucumber BDD, and comprehensive test coverage
- **CI/CD**: Jenkins pipeline with SonarQube integration
- **Containerization**: Docker and Kubernetes deployment ready
- **Logging**: Structured logging with Log4j2

## 📋 Prerequisites

- Java 21
- Maven 3.8+
- Docker & Docker Compose
- Node.js 16+ & npm (for frontend)
- PostgreSQL 15 (or use Docker)
- Redis (or use Docker)
- MongoDB (or use Docker)
- Kafka (or use Docker)

## 🛠️ Quick Start

### 1. Install Docker Desktop (if not installed)

Download from: https://www.docker.com/products/docker-desktop/

### 2. Start Infrastructure Services

**Note**: Newer Docker versions use `docker compose` (without hyphen)

```bash
docker compose up -d postgres redis mongodb zookeeper kafka
```

Or with older docker-compose:

```bash
docker-compose up -d postgres redis mongodb zookeeper kafka
```

### 2. Build and Run Backend

```bash
mvn clean install
mvn spring-boot:run
```

### 3. Setup and Run Frontend

```bash
cd frontend
npm install
npm start
```

### 4. Access the Application

- **Backend API**: http://localhost:8080
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **GraphQL**: http://localhost:8080/graphql
- **Frontend**: http://localhost:3000

## 📚 Documentation

- **[SETUP_INSTRUCTIONS.md](SETUP_INSTRUCTIONS.md)** - Detailed setup guide
- **[IMPLEMENTATION_GUIDE.md](IMPLEMENTATION_GUIDE.md)** - Comprehensive implementation guide

## 🏗️ Architecture

### Backend Services

- **Case Management Service**: Handles fraud case lifecycle
- **Transaction Service**: Manages transaction data
- **Fraud Detection Service**: Real-time fraud analysis
- **Notification Service**: Alerts and notifications

### Technology Stack

**Backend:**
- Spring Boot 3.5.7
- Spring Security with OAuth 2.0
- Spring Data JPA
- Hibernate with second-level cache
- Redis for caching
- MongoDB for unstructured data
- Apache Kafka for event streaming
- GraphQL
- Log4j2 for logging

**Frontend:**
- React 17
- React Router
- Axios for API calls
- Bootstrap 5
- React Testing Library

**Infrastructure:**
- Docker & Docker Compose
- Kubernetes
- Jenkins CI/CD
- SonarQube for code quality

## 🧪 Testing

### Run All Tests

```bash
mvn test
```

### Run Specific Test Suites

```bash
# Unit tests
mvn test -Dtest=CaseRepositoryTest

# Integration tests
mvn test -Dtest=CaseServiceIntegrationTest

# Cucumber BDD tests
mvn test -Dtest=CaseManagementStepDefinitions
```

### Test Coverage

```bash
mvn clean test jacoco:report
# Report: target/site/jacoco/index.html
```

## 🐳 Docker

### Build Image

```bash
docker build -t fraud-detection-service:latest .
```

### Run with Docker Compose

```bash
# New syntax (recommended)
docker compose up

# Or old syntax
docker-compose up
```

## ☸️ Kubernetes Deployment

```bash
# Create namespace
kubectl create namespace fraud-detection

# Deploy
kubectl apply -f k8s/deployment.yaml

# Check status
kubectl get pods -n fraud-detection
```

## 🔒 Security Configuration

Update OAuth 2.0 / OIDC settings in `application.properties`:

```properties
spring.security.oauth2.resourceserver.jwt.jwk-set-uri=https://your-oidc-provider/.well-known/jwks.json
spring.security.oauth2.resourceserver.jwt.issuer-uri=https://your-oidc-provider
```

## 📊 API Documentation

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI Spec**: http://localhost:8080/v3/api-docs

## 🔄 CI/CD Pipeline

The Jenkins pipeline includes:
- Code checkout
- Build and compile
- Unit and integration tests
- SonarQube code quality analysis
- Docker image build and push
- Kubernetes deployment

Configure Jenkins with:
- Docker registry credentials
- Kubernetes cluster access
- SonarQube server connection

## 📝 Environment Variables

Key environment variables:

```bash
# Database
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/frauddb
SPRING_DATASOURCE_USERNAME=frauduser
SPRING_DATASOURCE_PASSWORD=fraudpass

# Redis
REDIS_HOST=localhost
REDIS_PORT=6379

# MongoDB
SPRING_DATA_MONGODB_URI=mongodb://localhost:27017/frauddb

# Kafka
SPRING_KAFKA_BOOTSTRAP_SERVERS=localhost:9092

# OAuth 2.0
OIDC_JWK_SET_URI=https://your-oidc-provider/.well-known/jwks.json
OIDC_ISSUER_URI=https://your-oidc-provider
```

## 🎯 Next Steps

1. **Configure OAuth Provider**: Set up your OIDC provider and update configuration
2. **Create Initial Data**: Set up seed data or migrations
3. **Configure CI/CD**: Update Jenkinsfile with your registry and cluster details
4. **Set up Monitoring**: Configure application monitoring and alerting
5. **Review Security**: Update security settings for production environment

## 🤝 Contributing

1. Create a feature branch
2. Make your changes
3. Write/update tests
4. Ensure all tests pass
5. Submit a pull request

## 📄 License

This project is proprietary software for Mastercard.

## 📞 Support

For issues and questions, please contact the development team.

---

**Built with ❤️ using Spring Boot, React, and modern enterprise patterns**

