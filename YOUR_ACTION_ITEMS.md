# Your Action Items - What You Need to Do

## ✅ What Has Been Implemented

All the features from the implementation guide have been added to your project:

1. ✅ **All Dependencies** - Updated `pom.xml` with Swagger, Security, Redis, MongoDB, GraphQL, Log4j2, Cucumber, etc.
2. ✅ **Swagger/OpenAPI** - Configuration and annotations added
3. ✅ **Spring Security** - OAuth 2.0/OIDC configuration
4. ✅ **Redis Caching** - Configuration and cache annotations
5. ✅ **MongoDB** - Document models and repositories
6. ✅ **Kafka** - Producers and consumers for fraud events
7. ✅ **GraphQL** - Schema and resolvers
8. ✅ **Java 18+ Features** - Pattern matching, switch expressions, records in CaseServiceImpl
9. ✅ **Log4j2** - Logging configuration
10. ✅ **CaseService Implementation** - Full implementation with all methods
11. ✅ **Docker** - Dockerfile, docker-compose.yml, .dockerignore
12. ✅ **Kubernetes** - Deployment YAML files
13. ✅ **Jenkins** - CI/CD pipeline
14. ✅ **Cucumber BDD** - Feature files and step definitions
15. ✅ **React Frontend** - Basic structure with components
16. ✅ **Application Properties** - All configurations

## 🔧 What You Need to Do

### 1. Install Dependencies & Build

```bash
# Navigate to project
cd "/Users/pmakamjr/Eva Class/Mastercard"

# Download Maven dependencies (this may take a few minutes)
mvn clean install -DskipTests
```

**Note**: First build may take 5-10 minutes to download all dependencies.

### 2. Install Infrastructure Services

**For macOS 12 (Monterey) or older**: See `DOCKER_SETUP_MACOS12.md` for installation options.

**For macOS 13+ (Ventura/Sonoma)**: Install Docker Desktop from https://www.docker.com/products/docker-desktop/

**Quick Option (Recommended for macOS 12)**: Install services manually via Homebrew:
```bash
brew install postgresql@15 redis mongodb-community@7 kafka
brew services start postgresql@15 redis mongodb-community@7
# Create database (see DOCKER_SETUP_MACOS12.md for details)
```

### 3. Start Infrastructure Services

**If using Docker Desktop:**
```bash
# Newer Docker versions use `docker compose` (without hyphen)
docker compose up -d postgres redis mongodb zookeeper kafka

# Verify services are running
docker ps
```

**If using manual installation (macOS 12):**
```bash
# Start all services
brew services start postgresql@15
brew services start redis
brew services start mongodb-community@7
brew services start zookeeper
brew services start kafka

# Verify services are running
brew services list

# Create PostgreSQL database
createdb frauddb
psql frauddb -c "CREATE USER frauduser WITH PASSWORD 'fraudpass';"
psql frauddb -c "GRANT ALL PRIVILEGES ON DATABASE frauddb TO frauduser;"
```

See `DOCKER_SETUP_MACOS12.md` for detailed instructions.

### 3. Configure OAuth 2.0 Provider (Required for Security)

**Option A: Use a Mock/Development Provider**
- For development, you can temporarily disable security or use a mock JWT decoder
- Update `SecurityConfig.java` to allow all requests for testing

**Option B: Configure Real OAuth Provider**
- Update `application.properties`:
  ```properties
  spring.security.oauth2.resourceserver.jwt.jwk-set-uri=https://your-oidc-provider/.well-known/jwks.json
  spring.security.oauth2.resourceserver.jwt.issuer-uri=https://your-oidc-provider
  ```

### 4. Create Initial User Data

You need to create at least one user in the database for the system to work. Options:

**Option A: Use a CommandLineRunner** (Recommended for development)
Create a file: `src/main/java/MasterCard/Mastercard/config/DataInitializer.java`

```java
package MasterCard.Mastercard.config;

import MasterCard.Mastercard.model.TeamEntity;
import MasterCard.Mastercard.model.UserEntity;
import MasterCard.Mastercard.repository.TeamRepository;
import MasterCard.Mastercard.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {
    
    private final UserRepository userRepository;
    private final TeamRepository teamRepository;
    
    public DataInitializer(UserRepository userRepository, TeamRepository teamRepository) {
        this.userRepository = userRepository;
        this.teamRepository = teamRepository;
    }
    
    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            TeamEntity team = new TeamEntity("Fraud Analysis Team");
            team = teamRepository.save(team);
            
            UserEntity user = new UserEntity();
            user.setUsername("admin");
            user.setDisplayName("Admin User");
            user.setEmail("admin@mastercard.com");
            user.setTeam(team);
            user.setIsActive(true);
            userRepository.save(user);
        }
    }
}
```

**Option B: Use SQL Script**
Create a SQL migration script to insert initial data.

### 5. Run the Application

```bash
# Run Spring Boot application
mvn spring-boot:run

# Or run the JAR
java -jar target/Mastercard-0.0.1-SNAPSHOT.jar
```

### 6. Test the Application

```bash
# Run all tests
mvn test

# Check test coverage
mvn clean test jacoco:report
# Open: target/site/jacoco/index.html
```

### 7. Setup Frontend (Optional)

```bash
cd frontend
npm install
npm start
```

### 8. Access Swagger UI

Once the application is running:
- Open: http://localhost:8080/swagger-ui.html
- Explore the API documentation

### 9. Configure CI/CD (When Ready)

**Jenkins:**
1. Update `Jenkinsfile` with your Docker registry URL
2. Update Kubernetes namespace and cluster details
3. Configure SonarQube server connection

**SonarQube:**
1. Update `sonar-project.properties` with your project key
2. Configure SonarQube server URL

### 10. Production Deployment

**Docker:**
```bash
docker build -t your-registry.io/fraud-detection-service:latest .
docker push your-registry.io/fraud-detection-service:latest
```

**Kubernetes:**
```bash
# Update k8s/deployment.yaml with your registry
kubectl apply -f k8s/deployment.yaml
```

**PCF:**
```bash
cf login -a api.run.pivotal.io
cf push
```

## ⚠️ Important Notes

1. **First Build**: The first `mvn install` will download many dependencies (200+ MB). Be patient.

2. **Database**: Ensure PostgreSQL is running before starting the app, or use Docker Compose.

3. **Security**: For development/testing, you may want to temporarily disable security:
   - Comment out `@EnableWebSecurity` in `SecurityConfig.java`
   - Or update security rules to permit all requests

4. **GraphQL**: The GraphQL implementation uses `graphql-java-tools` which may need additional configuration. If you encounter issues, check the GraphQL dependencies.

5. **Kafka Topics**: Create the Kafka topic manually if needed:
   ```bash
   docker exec -it fraud-kafka kafka-topics --create --topic fraud-events --bootstrap-server localhost:9092 --partitions 1 --replication-factor 1
   ```

## 🐛 Troubleshooting

### Build Errors

If you see dependency errors:
```bash
# Clean and rebuild
mvn clean install -U
```

### Port Conflicts

If port 8080 is in use:
```bash
# Update application.properties
server.port=8081
```

### Database Connection

If database connection fails:
```bash
# Check if PostgreSQL is running
docker ps | grep postgres

# Check connection
psql -h localhost -U frauduser -d frauddb
```

### Kafka Connection

If Kafka connection fails:
```bash
# Check if Kafka is running
docker ps | grep kafka

# Check Kafka logs
docker logs fraud-kafka
```

## 📞 Need Help?

1. Check `SETUP_INSTRUCTIONS.md` for detailed setup steps
2. Review `IMPLEMENTATION_GUIDE.md` for implementation details
3. Check application logs in `logs/fraud-detection.log`
4. Review Swagger UI for API documentation

## ✅ Verification Checklist

- [ ] Maven build succeeds
- [ ] Docker services are running
- [ ] Application starts without errors
- [ ] Swagger UI is accessible
- [ ] Tests pass
- [ ] Frontend runs (if using)
- [ ] Database connection works
- [ ] Redis connection works
- [ ] Kafka connection works

---

**You're all set! Start with step 1 and work through the list. Good luck! 🚀**

