t# Setup Instructions

## Prerequisites

1. **Java 21** - Install JDK 21
2. **Maven 3.8+** - Build tool
3. **Docker & Docker Compose** - For running infrastructure services
4. **Node.js 16+ & npm** - For React frontend
5. **PostgreSQL 15** (optional if using Docker)
6. **Redis** (optional if using Docker)
7. **MongoDB** (optional if using Docker)
8. **Kafka** (optional if using Docker)

## Step-by-Step Setup

### 1. Clone and Navigate to Project

```bash
cd "/Users/pmakamjr/Eva Class/Mastercard"
```

### 2. Install Docker Desktop (if not already installed)

Download from: https://www.docker.com/products/docker-desktop/

Open Docker Desktop and wait for it to start.

### 3. Start Infrastructure Services with Docker Compose

**Note**: Newer Docker versions use `docker compose` (without hyphen)

```bash
docker compose up -d postgres redis mongodb zookeeper kafka
```

Or if you have the older docker-compose installed:

```bash
docker-compose up -d postgres redis mongodb zookeeper kafka
```

This will start:
- PostgreSQL on port 5432
- Redis on port 6379
- MongoDB on port 27017
- Zookeeper on port 2181
- Kafka on port 9092

### 3. Build the Application

```bash
mvn clean install -DskipTests
```

### 4. Run the Application

```bash
mvn spring-boot:run
```

Or run the JAR:

```bash
java -jar target/Mastercard-0.0.1-SNAPSHOT.jar
```

### 5. Verify Application is Running

- Application: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html
- API Docs: http://localhost:8080/v3/api-docs
- GraphQL: http://localhost:8080/graphql

### 6. Setup Frontend (React)

```bash
cd frontend
npm install
npm start
```

Frontend will run on http://localhost:3000

## Configuration

### Environment Variables

Create a `.env` file or set environment variables:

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

# OAuth 2.0 / OIDC
OIDC_JWK_SET_URI=https://your-oidc-provider/.well-known/jwks.json
OIDC_ISSUER_URI=https://your-oidc-provider
```

## Running Tests

### Unit Tests

```bash
mvn test
```

### Integration Tests

```bash
mvn test -Dtest=CaseServiceIntegrationTest
```

### Cucumber BDD Tests

```bash
mvn test -Dtest=CaseManagementStepDefinitions
```

### Test Coverage Report

```bash
mvn clean test jacoco:report
# Report available at: target/site/jacoco/index.html
```

## Docker Build

```bash
docker build -t fraud-detection-service:latest .
```

## Kubernetes Deployment

```bash
# Create namespace
kubectl create namespace fraud-detection

# Apply deployment
kubectl apply -f k8s/deployment.yaml

# Check status
kubectl get pods -n fraud-detection
```

## PCF Deployment

```bash
# Login to PCF
cf login -a api.run.pivotal.io

# Deploy
cf push
```

## Troubleshooting

### Port Already in Use

If port 8080 is in use:
```bash
# Change in application.properties
server.port=8081
```

### Database Connection Issues

Ensure PostgreSQL is running:
```bash
docker ps | grep postgres
```

### Kafka Connection Issues

Ensure Kafka is running:
```bash
docker ps | grep kafka
```

### Redis Connection Issues

Ensure Redis is running:
```bash
docker ps | grep redis
```

## Next Steps

1. **Configure OAuth 2.0 Provider**: Update `OIDC_JWK_SET_URI` and `OIDC_ISSUER_URI` in application.properties
2. **Create Initial Users**: Use a data migration script or CommandLineRunner
3. **Configure CI/CD**: Update Jenkinsfile with your registry and cluster details
4. **Set up Monitoring**: Configure logging and monitoring tools
5. **Review Security**: Update security configurations for production

## Additional Resources

- See `IMPLEMENTATION_GUIDE.md` for detailed implementation steps
- API documentation available at `/swagger-ui.html`
- GraphQL schema at `/graphql`

