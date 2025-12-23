# Docker Setup for macOS 12 (Monterey)

## Option 1: Install Older Docker Desktop (Recommended)

Docker Desktop 4.0+ requires macOS 13+, but Docker Desktop 4.0.0 works with macOS 12.

### Download Docker Desktop 4.0.0 for macOS 12

1. Go to Docker Desktop release notes: https://docs.docker.com/desktop/release-notes/
2. Download Docker Desktop 4.0.0 (last version supporting macOS 12)
3. Direct download link (if available): https://desktop.docker.com/mac/main/amd64/Docker.dmg
4. Or search for "Docker Desktop 4.0.0 download" in your browser

### Install Steps

```bash
# Download the .dmg file
# Open it and drag Docker to Applications
# Open Docker Desktop from Applications
# Wait for it to start
```

## Option 2: Install Services Manually (No Docker Required)

Since Docker Desktop isn't easily available, you can install and run services directly on macOS:

### Install PostgreSQL

```bash
brew install postgresql@15
brew services start postgresql@15

# Create database
createdb frauddb
psql frauddb -c "CREATE USER frauduser WITH PASSWORD 'fraudpass';"
psql frauddb -c "GRANT ALL PRIVILEGES ON DATABASE frauddb TO frauduser;"
```

### Install Redis

```bash
brew install redis
brew services start redis
```

### Install MongoDB

```bash
brew tap mongodb/brew
brew install mongodb-community@7
brew services start mongodb-community@7
```

### Install Kafka (More Complex)

Kafka requires Zookeeper. You can either:

**Option A: Use Confluent Platform (Easier)**
```bash
brew install confluentinc/tap/confluent-platform
confluent local services start
```

**Option B: Install Kafka and Zookeeper separately**
```bash
brew install kafka
brew install zookeeper
brew services start zookeeper
brew services start kafka
```

## Option 3: Use Docker Machine (Legacy)

Docker Machine is an older tool that works with macOS 12:

```bash
# Install Docker Machine
brew install docker-machine

# Create a Docker machine
docker-machine create --driver virtualbox default

# Start the machine
docker-machine start default

# Set environment variables
eval $(docker-machine env default)

# Now you can use docker commands
docker ps
```

However, this is more complex and not recommended for beginners.

## Option 4: Update macOS (If Possible)

If your Mac supports it, consider updating to macOS 13 (Ventura) or later:

1. Check if your Mac supports newer macOS: https://www.apple.com/macos/
2. Update via System Preferences > Software Update
3. Then install Docker Desktop normally

## Recommended Approach for macOS 12

**I recommend Option 2 (Install Services Manually)** because:
- ✅ Works immediately without Docker compatibility issues
- ✅ Services run natively on macOS
- ✅ Easier to debug and manage
- ✅ No virtualization overhead

## Update Application Properties

If you use Option 2, your `application.properties` should work as-is since services run on localhost:

```properties
# These will work with locally installed services
spring.datasource.url=jdbc:postgresql://localhost:5432/frauddb
spring.data.redis.host=localhost
spring.data.mongodb.uri=mongodb://localhost:27017/frauddb
spring.kafka.bootstrap-servers=localhost:9092
```

## Quick Start with Manual Installation

```bash
# 1. Install all services
brew install postgresql@15 redis mongodb-community@7 kafka

# 2. Start all services
brew services start postgresql@15
brew services start redis
brew services start mongodb-community@7
brew services start zookeeper
brew services start kafka

# 3. Create PostgreSQL database
createdb frauddb
psql frauddb -c "CREATE USER frauduser WITH PASSWORD 'fraudpass';"
psql frauddb -c "GRANT ALL PRIVILEGES ON DATABASE frauddb TO frauduser;"

# 4. Verify services are running
brew services list

# 5. Build and run your application
mvn clean install -DskipTests
mvn spring-boot:run
```

## Troubleshooting

### PostgreSQL Connection Issues

```bash
# Check if PostgreSQL is running
brew services list | grep postgresql

# Check PostgreSQL logs
tail -f /usr/local/var/log/postgresql@15.log
```

### Redis Connection Issues

```bash
# Test Redis connection
redis-cli ping
# Should return: PONG
```

### MongoDB Connection Issues

```bash
# Check MongoDB status
brew services list | grep mongodb

# Connect to MongoDB
mongosh
```

### Kafka Issues

```bash
# Check Kafka status
brew services list | grep kafka

# Create topic manually if needed
kafka-topics --create --topic fraud-events --bootstrap-server localhost:9092 --partitions 1 --replication-factor 1
```

