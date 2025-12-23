# Comprehensive Implementation Guide
## Mastercard Fraud Detection & Case Management System

This guide provides step-by-step instructions to implement all enterprise-grade features and best practices into your Mastercard fraud detection application.

---

## Table of Contents

1. [Project Setup & Architecture](#1-project-setup--architecture)
2. [Java 18 Features & Modern Patterns](#2-java-18-features--modern-patterns)
3. [RESTful APIs with Swagger Documentation](#3-restful-apis-with-swagger-documentation)
4. [Database Optimization (Hibernate, Redis, MongoDB)](#4-database-optimization-hibernate-redis-mongodb)
5. [Security Implementation (Spring Security, OAuth 2.0, OIDC)](#5-security-implementation-spring-security-oauth-20-oidc)
6. [Event Streaming (Kafka/Pulsar)](#6-event-streaming-kafkapulsar)
7. [GraphQL Integration](#7-graphql-integration)
8. [Frontend Development (React 17)](#8-frontend-development-react-17)
9. [Testing Strategy (JUnit, Cucumber, BDD)](#9-testing-strategy-junit-cucumber-bdd)
10. [CI/CD Pipeline (Jenkins, SonarQube)](#10-cicd-pipeline-jenkins-sonarqube)
11. [Containerization & Deployment (Docker, EKS, PCF)](#11-containerization--deployment-docker-eks-pcf)
12. [Logging & Monitoring (Log4j2)](#12-logging--monitoring-log4j2)
13. [Version Control & Documentation (BitBucket)](#13-version-control--documentation-bitbucket)

---

## 1. Project Setup & Architecture

### 1.1 Microservices Architecture

**Step 1: Create Service Modules**

```
Mastercard/
├── fraud-detection-service/     # Core fraud detection
├── case-management-service/     # Case management
├── transaction-service/         # Transaction processing
├── notification-service/        # Alerts & notifications
├── api-gateway/                 # API Gateway (Spring Cloud Gateway)
└── common/                     # Shared libraries
```

**Step 2: Update Root POM for Multi-Module**

```xml
<!-- pom.xml (root) -->
<packaging>pom</packaging>
<modules>
    <module>fraud-detection-service</module>
    <module>case-management-service</module>
    <module>transaction-service</module>
    <module>notification-service</module>
    <module>api-gateway</module>
    <module>common</module>
</modules>
```

**Step 3: Add Spring Cloud Dependencies**

```xml
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.springframework.cloud</groupId>
            <artifactId>spring-cloud-dependencies</artifactId>
            <version>2023.0.0</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>
```

---

## 2. Java 18 Features & Modern Patterns

### 2.1 Pattern Matching & Switch Expressions

**Step 1: Update Case Status Handling**

```java
// CaseService.java
public CaseEntity changeStatus(Long caseId, String newStatus, String comment) {
    return caseRepository.findById(caseId).map(caseEntity -> {
        String oldStatus = caseEntity.getStatus();
        
        // Pattern matching with switch expressions
        String action = switch (newStatus) {
            case "OPEN" -> "Case opened";
            case "UNDER_REVIEW" -> "Case under review";
            case "RESOLVED" -> "Case resolved";
            case "CLOSED" -> "Case closed";
            default -> "Status changed";
        };
        
        caseEntity.setStatus(newStatus);
        caseEntity.setUpdatedAt(OffsetDateTime.now());
        
        // Record pattern for event logging
        record StatusChange(String caseId, String oldStatus, String newStatus, String action) {}
        logStatusChange(new StatusChange(caseId.toString(), oldStatus, newStatus, action));
        
        return caseRepository.save(caseEntity);
    }).orElseThrow(() -> new CaseNotFoundException(caseId));
}
```

### 2.2 Virtual Threads (Java 21 - Project Loom)

**Step 1: Configure Virtual Threads**

```java
// MastercardApplication.java
@Configuration
public class ThreadConfig {
    
    @Bean
    public ExecutorService virtualThreadExecutor() {
        return Executors.newVirtualThreadPerTaskExecutor();
    }
    
    @Bean
    public TaskExecutor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setTaskDecorator(runnable -> 
            Thread.ofVirtual().name("fraud-task-", 0).start(runnable)
        );
        return executor;
    }
}
```

**Step 2: Use Virtual Threads in Services**

```java
@Service
public class FraudDetectionService {
    
    @Async("taskExecutor")
    public CompletableFuture<FraudScore> analyzeTransaction(TransactionEntity txn) {
        // Heavy computation on virtual thread
        return CompletableFuture.supplyAsync(() -> {
            // Fraud analysis logic
            return calculateFraudScore(txn);
        });
    }
}
```

---

## 3. RESTful APIs with Swagger Documentation

### 3.1 Add Swagger/OpenAPI Dependencies

**Step 1: Update pom.xml**

```xml
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>2.3.0</version>
</dependency>
```

### 3.2 Configure Swagger

**Step 1: Create Swagger Configuration**

```java
// SwaggerConfig.java
package MasterCard.Mastercard.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {
    
    @Bean
    public OpenAPI fraudDetectionAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("Mastercard Fraud Detection API")
                .version("1.0.0")
                .description("Real-Time Fraud Insights & Case Management Portal")
                .contact(new Contact()
                    .name("API Support")
                    .email("api-support@mastercard.com")))
            .addSecurityItem(new SecurityRequirement().addList("Bearer Authentication"))
            .components(new io.swagger.v3.oas.models.Components()
                .addSecuritySchemes("Bearer Authentication",
                    new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")));
    }
}
```

### 3.3 Add API Documentation Annotations

**Step 1: Update Controllers**

```java
// CaseController.java
@RestController
@RequestMapping("/api/cases")
@Tag(name = "Case Management", description = "APIs for managing fraud cases")
public class CaseController {
    
    @Operation(summary = "Get case by ID", description = "Retrieves a case by its unique identifier")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Case found"),
        @ApiResponse(responseCode = "404", description = "Case not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<CaseEntity> getCaseById(
            @Parameter(description = "Case ID", required = true) @PathVariable Long id) {
        // Implementation
    }
    
    @Operation(summary = "Search cases", description = "Search cases with filters")
    @GetMapping
    public ResponseEntity<Page<CaseEntity>> searchCases(
            @Parameter(description = "Case status") @RequestParam(required = false) String status,
            @Parameter(description = "Assignee ID") @RequestParam(required = false) Long assigneeId,
            @Parameter(description = "Page number") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size,
            Pageable pageable) {
        // Implementation with pagination
    }
}
```

**Step 2: Access Swagger UI**

- URL: `http://localhost:8080/swagger-ui.html`
- API Docs: `http://localhost:8080/v3/api-docs`

---

## 4. Database Optimization (Hibernate, Redis, MongoDB)

### 4.1 Hibernate Optimization

**Step 1: Configure Second-Level Cache**

```xml
<!-- pom.xml -->
<dependency>
    <groupId>org.hibernate.orm</groupId>
    <artifactId>hibernate-jcache</artifactId>
</dependency>
<dependency>
    <groupId>org.ehcache</groupId>
    <artifactId>ehcache</artifactId>
</dependency>
```

**Step 2: Update application.properties**

```properties
# Hibernate Cache Configuration
spring.jpa.properties.hibernate.cache.use_second_level_cache=true
spring.jpa.properties.hibernate.cache.use_query_cache=true
spring.jpa.properties.hibernate.cache.region.factory_class=org.hibernate.cache.jcache.JCacheRegionFactory
spring.jpa.properties.hibernate.javax.cache.provider=org.ehcache.jsr107.EhcacheCachingProvider
```

**Step 3: Add Cache Annotations to Entities**

```java
// CaseEntity.java
@Entity
@Table(name = "cases")
@Cacheable
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
public class CaseEntity {
    // Entity code
}
```

### 4.2 Redis Integration

**Step 1: Add Redis Dependencies**

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-redis</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-cache</artifactId>
</dependency>
```

**Step 2: Configure Redis**

```java
// RedisConfig.java
@Configuration
@EnableCaching
public class RedisConfig {
    
    @Bean
    public RedisConnectionFactory redisConnectionFactory() {
        RedisStandaloneConfiguration config = new RedisStandaloneConfiguration();
        config.setHostName("localhost");
        config.setPort(6379);
        return new LettuceConnectionFactory(config);
    }
    
    @Bean
    public RedisTemplate<String, Object> redisTemplate() {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(redisConnectionFactory());
        template.setDefaultSerializer(new GenericJackson2JsonRedisSerializer());
        return template;
    }
}
```

**Step 3: Use Redis Caching in Services**

```java
@Service
public class CaseService {
    
    @Cacheable(value = "cases", key = "#id")
    public Optional<CaseEntity> findById(Long id) {
        return caseRepository.findById(id);
    }
    
    @CacheEvict(value = "cases", key = "#case.id")
    public CaseEntity updateCase(CaseEntity case) {
        return caseRepository.save(case);
    }
}
```

### 4.3 MongoDB Integration

**Step 1: Add MongoDB Dependencies**

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-mongodb</artifactId>
</dependency>
```

**Step 2: Create MongoDB Document**

```java
// FraudEventDocument.java
@Document(collection = "fraud_events")
public class FraudEventDocument {
    @Id
    private String id;
    private String transactionId;
    private BigDecimal fraudScore;
    private Map<String, Object> metadata;
    private OffsetDateTime timestamp;
    // Getters/Setters
}
```

**Step 3: Create MongoDB Repository**

```java
// FraudEventRepository.java
public interface FraudEventRepository extends MongoRepository<FraudEventDocument, String> {
    List<FraudEventDocument> findByTransactionId(String transactionId);
    List<FraudEventDocument> findByTimestampBetween(OffsetDateTime from, OffsetDateTime to);
}
```

---

## 5. Security Implementation (Spring Security, OAuth 2.0, OIDC)

### 5.1 Add Security Dependencies

**Step 1: Update pom.xml**

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-oauth2-resource-server</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-oauth2-client</artifactId>
</dependency>
```

### 5.2 Configure OAuth 2.0 Resource Server

**Step 1: Security Configuration**

```java
// SecurityConfig.java
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/public/**").permitAll()
                .requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()
                .requestMatchers("/api/cases/**").hasRole("FRAUD_ANALYST")
                .requestMatchers("/api/transactions/**").hasAnyRole("FRAUD_ANALYST", "ADMIN")
                .anyRequest().authenticated()
            )
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt
                    .jwtDecoder(jwtDecoder())
                )
            )
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            );
        return http.build();
    }
    
    @Bean
    public JwtDecoder jwtDecoder() {
        return NimbusJwtDecoder.withJwkSetUri("https://your-oidc-provider/.well-known/jwks.json")
            .build();
    }
}
```

### 5.3 Configure OAuth 2.0 Client (for Frontend)

**Step 1: application.properties**

```properties
# OAuth 2.0 / OIDC Configuration
spring.security.oauth2.client.registration.oidc.client-id=your-client-id
spring.security.oauth2.client.registration.oidc.client-secret=your-client-secret
spring.security.oauth2.client.registration.oidc.scope=openid,profile,email
spring.security.oauth2.client.provider.oidc.issuer-uri=https://your-oidc-provider
```

### 5.4 Extract User Information from JWT

**Step 1: Create JWT Utility**

```java
// JwtUtils.java
@Component
public class JwtUtils {
    
    public String getUsername(Jwt jwt) {
        return jwt.getClaimAsString("preferred_username");
    }
    
    public String getEmail(Jwt jwt) {
        return jwt.getClaimAsString("email");
    }
    
    public List<String> getRoles(Jwt jwt) {
        return jwt.getClaimAsStringList("roles");
    }
}
```

---

## 6. Event Streaming (Kafka/Pulsar)

### 6.1 Kafka Configuration (Already Added)

**Step 1: Create Kafka Producer**

```java
// FraudEventProducer.java
@Service
public class FraudEventProducer {
    
    private final KafkaTemplate<String, FraudEvent> kafkaTemplate;
    private static final String TOPIC = "fraud-events";
    
    public FraudEventProducer(KafkaTemplate<String, FraudEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }
    
    public void sendFraudEvent(FraudEvent event) {
        kafkaTemplate.send(TOPIC, event.getTransactionId(), event);
    }
}
```

**Step 2: Create Kafka Consumer**

```java
// FraudEventConsumer.java
@Service
public class FraudEventConsumer {
    
    @KafkaListener(topics = "fraud-events", groupId = "case-management-service")
    public void consumeFraudEvent(FraudEvent event) {
        // Process fraud event and create case if needed
        if (event.getFraudScore() > 0.8) {
            caseService.openCaseFromTransaction(event.getTransactionId(), "AUTH_FRAUD", (short) 1);
        }
    }
}
```

### 6.2 Pulsar Integration (Alternative)

**Step 1: Add Pulsar Dependencies**

```xml
<dependency>
    <groupId>org.apache.pulsar</groupId>
    <artifactId>pulsar-client</artifactId>
    <version>3.0.0</version>
</dependency>
```

**Step 2: Create Pulsar Producer**

```java
// PulsarProducer.java
@Service
public class PulsarProducer {
    
    private final PulsarClient client;
    private final Producer<FraudEvent> producer;
    
    public PulsarProducer() throws PulsarClientException {
        this.client = PulsarClient.builder()
            .serviceUrl("pulsar://localhost:6650")
            .build();
        this.producer = client.newProducer(Schema.JSON(FraudEvent.class))
            .topic("fraud-events")
            .create();
    }
    
    public void sendEvent(FraudEvent event) throws PulsarClientException {
        producer.send(event);
    }
}
```

---

## 7. GraphQL Integration

### 7.1 Add GraphQL Dependencies

**Step 1: Update pom.xml**

```xml
<dependency>
    <groupId>com.graphql-java</groupId>
    <artifactId>graphql-spring-boot-starter</artifactId>
    <version>5.0.2</version>
</dependency>
<dependency>
    <groupId>com.graphql-java</groupId>
    <artifactId>graphql-java-tools</artifactId>
    <version>5.2.4</version>
</dependency>
```

### 7.2 Create GraphQL Schema

**Step 1: Create schema.graphqls**

```graphql
# src/main/resources/graphql/schema.graphqls
type Query {
    case(id: ID!): Case
    cases(status: String, assigneeId: ID): [Case]
    transaction(id: ID!): Transaction
}

type Case {
    id: ID!
    caseNumber: String!
    status: String!
    caseType: String!
    priority: Int!
    openedBy: User!
    currentAssignee: User
    transactions: [Transaction!]!
    createdAt: String!
}

type Transaction {
    id: ID!
    externalTxnId: String!
    amount: Float!
    currency: String!
    status: String!
    fraudScore: Float
}

type User {
    id: ID!
    username: String!
    displayName: String!
    email: String!
}
```

### 7.3 Create GraphQL Resolvers

**Step 1: Query Resolver**

```java
// CaseQueryResolver.java
@Component
public class CaseQueryResolver implements GraphQLQueryResolver {
    
    private final CaseService caseService;
    
    public CaseQueryResolver(CaseService caseService) {
        this.caseService = caseService;
    }
    
    public Case getCase(Long id) {
        return caseService.findById(id)
            .map(this::toGraphQLCase)
            .orElse(null);
    }
    
    public List<Case> getCases(String status, Long assigneeId) {
        // Implementation
    }
    
    private Case toGraphQLCase(CaseEntity entity) {
        // Map entity to GraphQL type
    }
}
```

---

## 8. Frontend Development (React 17)

### 8.1 Create React Application

**Step 1: Initialize React App**

```bash
npx create-react-app fraud-portal-frontend
cd fraud-portal-frontend
npm install react-router-dom axios bootstrap
```

### 8.2 Create Component Structure

```
src/
├── components/
│   ├── CaseList.jsx
│   ├── CaseDetail.jsx
│   ├── TransactionList.jsx
│   └── Dashboard.jsx
├── services/
│   └── api.js
├── App.js
└── index.js
```

### 8.3 Create API Service

**Step 1: api.js**

```javascript
// src/services/api.js
import axios from 'axios';

const API_BASE_URL = process.env.REACT_APP_API_URL || 'http://localhost:8080/api';

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Add token interceptor
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

export const caseService = {
  getAll: (params) => api.get('/cases', { params }),
  getById: (id) => api.get(`/cases/${id}`),
  create: (data) => api.post('/cases', data),
  update: (id, data) => api.put(`/cases/${id}`, data),
};

export default api;
```

### 8.4 Create React Components

**Step 1: CaseList.jsx**

```javascript
// src/components/CaseList.jsx
import React, { useState, useEffect } from 'react';
import { caseService } from '../services/api';
import { useNavigate } from 'react-router-dom';

const CaseList = () => {
  const [cases, setCases] = useState([]);
  const [loading, setLoading] = useState(true);
  const navigate = useNavigate();

  useEffect(() => {
    fetchCases();
  }, []);

  const fetchCases = async () => {
    try {
      const response = await caseService.getAll({ status: 'OPEN' });
      setCases(response.data);
    } catch (error) {
      console.error('Error fetching cases:', error);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="container mt-4">
      <h2>Fraud Cases</h2>
      {loading ? (
        <p>Loading...</p>
      ) : (
        <table className="table table-striped">
          <thead>
            <tr>
              <th>Case Number</th>
              <th>Status</th>
              <th>Type</th>
              <th>Priority</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {cases.map((caseItem) => (
              <tr key={caseItem.id}>
                <td>{caseItem.caseNumber}</td>
                <td>{caseItem.status}</td>
                <td>{caseItem.caseType}</td>
                <td>{caseItem.priority}</td>
                <td>
                  <button
                    className="btn btn-primary"
                    onClick={() => navigate(`/cases/${caseItem.id}`)}
                  >
                    View
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
};

export default CaseList;
```

---

## 9. Testing Strategy (JUnit, Cucumber, BDD)

### 9.1 Unit Tests with JUnit 5

**Step 1: Add Testing Dependencies**

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-test</artifactId>
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>org.mockito</groupId>
    <artifactId>mockito-core</artifactId>
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>org.assertj</groupId>
    <artifactId>assertj-core</artifactId>
    <scope>test</scope>
</dependency>
```

### 9.2 Cucumber BDD Tests

**Step 1: Add Cucumber Dependencies**

```xml
<dependency>
    <groupId>io.cucumber</groupId>
    <artifactId>cucumber-java</artifactId>
    <version>7.14.0</version>
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>io.cucumber</groupId>
    <artifactId>cucumber-junit-platform-engine</artifactId>
    <version>7.14.0</version>
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>io.cucumber</groupId>
    <artifactId>cucumber-spring</artifactId>
    <version>7.14.0</version>
    <scope>test</scope>
</dependency>
```

**Step 2: Create Feature File**

```gherkin
# src/test/resources/features/case_management.feature
Feature: Case Management
  As a fraud analyst
  I want to manage fraud cases
  So that I can track and resolve fraud incidents

  Scenario: Create a case from a transaction
    Given a transaction with ID "TXN-123" exists
    And the transaction has fraud score of 0.9
    When I create a case from the transaction
    Then a new case should be created with status "OPEN"
    And the case should be linked to transaction "TXN-123"

  Scenario: Assign case to analyst
    Given a case with ID "CASE-456" exists
    And an analyst with ID "USER-789" exists
    When I assign the case to the analyst
    Then the case should have assignee "USER-789"
```

**Step 3: Create Step Definitions**

```java
// CaseManagementStepDefinitions.java
@SpringBootTest
@CucumberContextConfiguration
public class CaseManagementStepDefinitions {
    
    @Autowired
    private CaseService caseService;
    
    @Autowired
    private TransactionRepository transactionRepository;
    
    private TransactionEntity transaction;
    private CaseEntity createdCase;
    
    @Given("a transaction with ID {string} exists")
    public void a_transaction_exists(String txnId) {
        transaction = new TransactionEntity();
        transaction.setExternalTxnId(txnId);
        transaction = transactionRepository.save(transaction);
    }
    
    @When("I create a case from the transaction")
    public void create_case_from_transaction() {
        createdCase = caseService.openCaseFromTransaction(transaction, "AUTH_FRAUD", (short) 1);
    }
    
    @Then("a new case should be created with status {string}")
    public void verify_case_status(String expectedStatus) {
        assertThat(createdCase.getStatus()).isEqualTo(expectedStatus);
    }
}
```

### 9.3 Test Coverage with JaCoCo

**Step 1: Add JaCoCo Plugin**

```xml
<plugin>
    <groupId>org.jacoco</groupId>
    <artifactId>jacoco-maven-plugin</artifactId>
    <version>0.8.10</version>
    <executions>
        <execution>
            <goals>
                <goal>prepare-agent</goal>
            </goals>
        </execution>
        <execution>
            <id>report</id>
            <phase>test</phase>
            <goals>
                <goal>report</goal>
            </goals>
        </execution>
    </executions>
</plugin>
```

**Step 2: Generate Coverage Report**

```bash
mvn clean test jacoco:report
# Report available at: target/site/jacoco/index.html
```

---

## 10. CI/CD Pipeline (Jenkins, SonarQube)

### 10.1 Jenkins Pipeline

**Step 1: Create Jenkinsfile**

```groovy
// Jenkinsfile
pipeline {
    agent any
    
    environment {
        DOCKER_REGISTRY = 'your-registry.io'
        IMAGE_NAME = 'fraud-detection-service'
    }
    
    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }
        
        stage('Build') {
            steps {
                sh 'mvn clean compile'
            }
        }
        
        stage('Test') {
            steps {
                sh 'mvn test'
            }
            post {
                always {
                    junit 'target/surefire-reports/*.xml'
                    jacoco execPattern: 'target/jacoco.exec'
                }
            }
        }
        
        stage('SonarQube Analysis') {
            steps {
                withSonarQubeEnv('SonarQube') {
                    sh 'mvn sonar:sonar'
                }
            }
        }
        
        stage('Build Docker Image') {
            steps {
                sh '''
                    docker build -t ${DOCKER_REGISTRY}/${IMAGE_NAME}:${BUILD_NUMBER} .
                    docker push ${DOCKER_REGISTRY}/${IMAGE_NAME}:${BUILD_NUMBER}
                '''
            }
        }
        
        stage('Deploy to EKS') {
            steps {
                sh '''
                    kubectl set image deployment/fraud-detection-service \
                        fraud-detection-service=${DOCKER_REGISTRY}/${IMAGE_NAME}:${BUILD_NUMBER} \
                        -n fraud-detection
                '''
            }
        }
    }
    
    post {
        failure {
            emailext subject: "Build Failed: ${env.JOB_NAME}",
                     body: "Build ${env.BUILD_NUMBER} failed.",
                     to: "team@mastercard.com"
        }
    }
}
```

### 10.2 SonarQube Configuration

**Step 1: Add SonarQube Plugin**

```xml
<plugin>
    <groupId>org.sonarsource.scanner.maven</groupId>
    <artifactId>sonar-maven-plugin</artifactId>
    <version>3.10.0.2594</version>
</plugin>
```

**Step 2: Configure SonarQube Properties**

```properties
# sonar-project.properties
sonar.projectKey=mastercard-fraud-detection
sonar.projectName=Mastercard Fraud Detection
sonar.sources=src/main/java
sonar.tests=src/test/java
sonar.java.coveragePlugin=jacoco
sonar.coverage.jacoco.xmlReportPaths=target/site/jacoco/jacoco.xml
```

---

## 11. Containerization & Deployment (Docker, EKS, PCF)

### 11.1 Docker Configuration

**Step 1: Create Dockerfile**

```dockerfile
# Dockerfile
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

COPY target/Mastercard-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
```

**Step 2: Create .dockerignore**

```
target/
.git/
.idea/
*.md
```

**Step 3: Create docker-compose.yml**

```yaml
# docker-compose.yml
version: '3.8'
services:
  postgres:
    image: postgres:15
    environment:
      POSTGRES_DB: frauddb
      POSTGRES_USER: frauduser
      POSTGRES_PASSWORD: fraudpass
    ports:
      - "5432:5432"
  
  redis:
    image: redis:7-alpine
    ports:
      - "6379:6379"
  
  kafka:
    image: confluentinc/cp-kafka:latest
    environment:
      KAFKA_ZOOKEEPER_CONNECT: zookeeper:2181
    ports:
      - "9092:9092"
  
  zookeeper:
    image: confluentinc/cp-zookeeper:latest
    environment:
      ZOOKEEPER_CLIENT_PORT: 2181
  
  app:
    build: .
    ports:
      - "8080:8080"
    depends_on:
      - postgres
      - redis
      - kafka
    environment:
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/frauddb
      SPRING_REDIS_HOST: redis
```

### 11.2 EKS Deployment

**Step 1: Create Kubernetes Deployment**

```yaml
# k8s/deployment.yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: fraud-detection-service
spec:
  replicas: 3
  selector:
    matchLabels:
      app: fraud-detection-service
  template:
    metadata:
      labels:
        app: fraud-detection-service
    spec:
      containers:
      - name: fraud-detection-service
        image: your-registry.io/fraud-detection-service:latest
        ports:
        - containerPort: 8080
        env:
        - name: SPRING_DATASOURCE_URL
          valueFrom:
            secretKeyRef:
              name: db-secret
              key: url
        resources:
          requests:
            memory: "512Mi"
            cpu: "500m"
          limits:
            memory: "1Gi"
            cpu: "1000m"
---
apiVersion: v1
kind: Service
metadata:
  name: fraud-detection-service
spec:
  selector:
    app: fraud-detection-service
  ports:
  - port: 80
    targetPort: 8080
  type: LoadBalancer
```

### 11.3 PCF Deployment

**Step 1: Create manifest.yml**

```yaml
# manifest.yml
applications:
- name: fraud-detection-service
  memory: 1G
  instances: 2
  path: target/Mastercard-0.0.1-SNAPSHOT.jar
  env:
    SPRING_PROFILES_ACTIVE: prod
    JBP_CONFIG_OPEN_JDK_JRE: '{ jre: { version: 21.+ } }'
  services:
    - postgres-db
    - redis-cache
```

**Step 2: Deploy to PCF**

```bash
cf login -a api.run.pivotal.io
cf push
```

---

## 12. Logging & Monitoring (Log4j2)

### 12.1 Configure Log4j2

**Step 1: Add Log4j2 Dependencies**

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-logging</artifactId>
    <exclusions>
        <exclusion>
            <groupId>org.apache.logging.log4j</groupId>
            <artifactId>log4j-to-slf4j</artifactId>
        </exclusion>
    </exclusions>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-log4j2</artifactId>
</dependency>
```

**Step 2: Create log4j2.xml**

```xml
<!-- src/main/resources/log4j2.xml -->
<Configuration status="WARN">
    <Appenders>
        <Console name="Console" target="SYSTEM_OUT">
            <PatternLayout pattern="%d{yyyy-MM-dd HH:mm:ss} %-5level %logger{36} - %msg%n"/>
        </Console>
        
        <RollingFile name="FileAppender" fileName="logs/fraud-detection.log"
                     filePattern="logs/fraud-detection-%d{yyyy-MM-dd}-%i.log.gz">
            <PatternLayout pattern="%d{yyyy-MM-dd HH:mm:ss} %-5level %logger{36} - %msg%n"/>
            <Policies>
                <TimeBasedTriggeringPolicy/>
                <SizeBasedTriggeringPolicy size="100MB"/>
            </Policies>
            <DefaultRolloverStrategy max="10"/>
        </RollingFile>
    </Appenders>
    
    <Loggers>
        <Logger name="MasterCard.Mastercard" level="DEBUG"/>
        <Root level="INFO">
            <AppenderRef ref="Console"/>
            <AppenderRef ref="FileAppender"/>
        </Root>
    </Loggers>
</Configuration>
```

**Step 3: Use Structured Logging**

```java
// CaseService.java
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

@Service
public class CaseService {
    private static final Logger logger = LoggerFactory.getLogger(CaseService.class);
    
    public CaseEntity openCaseFromTransaction(TransactionEntity transaction, String caseType, Short priority) {
        MDC.put("transactionId", transaction.getExternalTxnId());
        MDC.put("caseType", caseType);
        
        logger.info("Opening case from transaction", 
            kv("transactionId", transaction.getId()),
            kv("caseType", caseType),
            kv("priority", priority));
        
        try {
            CaseEntity case = createCase(transaction, caseType, priority);
            logger.info("Case created successfully", kv("caseId", case.getId()));
            return case;
        } catch (Exception e) {
            logger.error("Failed to create case", e);
            throw e;
        } finally {
            MDC.clear();
        }
    }
}
```

---

## 13. Version Control & Documentation (BitBucket)

### 13.1 Git Workflow

**Step 1: Branching Strategy**

```bash
# Main branches
main          # Production-ready code
develop       # Integration branch

# Feature branches
feature/case-management
feature/fraud-detection

# Release branches
release/1.0.0

# Hotfix branches
hotfix/critical-bug
```

**Step 2: Create .gitignore**

```
target/
.idea/
*.iml
.DS_Store
logs/
.env
```

### 13.2 BitBucket Wiki Documentation

**Step 1: Create Wiki Pages**

- **API Documentation**: Document all REST endpoints
- **Architecture Overview**: System design and component interactions
- **Deployment Guide**: Step-by-step deployment instructions
- **Development Setup**: Local development environment setup
- **Troubleshooting**: Common issues and solutions

**Step 2: API Documentation Template**

```markdown
# Case Management API

## GET /api/cases/{id}

Retrieves a case by ID.

### Request
- Path Parameter: `id` (Long) - Case ID

### Response
- 200 OK: CaseEntity
- 404 Not Found: Case not found

### Example
```json
GET /api/cases/123

Response:
{
  "id": 123,
  "caseNumber": "CASE-001",
  "status": "OPEN",
  "caseType": "AUTH_FRAUD"
}
```
```

---

## Next Steps

1. **Prioritize Implementation**: Start with core features (Security, APIs, Database)
2. **Incremental Development**: Implement features one module at a time
3. **Testing**: Write tests alongside development (TDD approach)
4. **Documentation**: Keep documentation updated as you develop
5. **Code Reviews**: Use BitBucket pull requests for code reviews
6. **Monitoring**: Set up monitoring and alerting in production

---

## Additional Resources

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [React Documentation](https://react.dev/)
- [Kubernetes Documentation](https://kubernetes.io/docs/)
- [Docker Documentation](https://docs.docker.com/)

---

**Note**: This is a comprehensive guide. Implement features incrementally based on business priorities and team capacity.

