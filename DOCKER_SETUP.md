# Docker Setup Instructions

## Install Docker Desktop for Mac

### Option 1: Download from Docker Website (Recommended)

1. Go to https://www.docker.com/products/docker-desktop/
2. Download Docker Desktop for Mac (Apple Silicon or Intel)
3. Install the `.dmg` file
4. Open Docker Desktop from Applications
5. Wait for Docker to start (you'll see the Docker icon in the menu bar)

### Option 2: Install via Homebrew

```bash
brew install --cask docker
```

Then open Docker Desktop from Applications.

## Verify Docker Installation

```bash
# Check Docker version
docker --version

# Check Docker Compose version (new syntax)
docker compose version
```

## Important: Docker Compose Command Syntax

**New Docker versions use `docker compose` (without hyphen) instead of `docker-compose`**

### Old Syntax (deprecated):
```bash
docker-compose up -d
```

### New Syntax (current):
```bash
docker compose up -d
```

## Start Infrastructure Services

Once Docker is installed and running:

```bash
# Navigate to project directory
cd "/Users/pmakamjr/Eva Class/Mastercard"

# Start all services using the new syntax
docker compose up -d postgres redis mongodb zookeeper kafka

# Or start all services
docker compose up -d

# Check running containers
docker ps

# View logs
docker compose logs -f

# Stop services
docker compose down
```

## Troubleshooting

### Docker Desktop Not Starting

1. Make sure you have enough disk space (Docker needs ~10GB)
2. Check System Preferences > Security & Privacy for Docker permissions
3. Restart Docker Desktop

### Port Already in Use

If ports 5432, 6379, 27017, 2181, or 9092 are already in use:

```bash
# Check what's using the port
lsof -i :5432

# Stop the conflicting service or change ports in docker-compose.yml
```

### Permission Denied

If you get permission errors:

```bash
# Add your user to docker group (Linux)
sudo usermod -aG docker $USER

# On Mac, Docker Desktop handles permissions automatically
```

## Alternative: Use Individual Docker Commands

If you prefer not to use docker-compose, you can run each service individually:

```bash
# PostgreSQL
docker run -d --name fraud-postgres \
  -e POSTGRES_DB=frauddb \
  -e POSTGRES_USER=frauduser \
  -e POSTGRES_PASSWORD=fraudpass \
  -p 5432:5432 \
  postgres:15

# Redis
docker run -d --name fraud-redis \
  -p 6379:6379 \
  redis:7-alpine

# MongoDB
docker run -d --name fraud-mongodb \
  -p 27017:27017 \
  mongo:7
```

## Next Steps

After Docker is installed and services are running:

1. Verify services are up: `docker ps`
2. Build the application: `mvn clean install -DskipTests`
3. Run the application: `mvn spring-boot:run`

