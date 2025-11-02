# Infrastructure Setup Guide

This guide explains how to set up and run the AI Report Summary Generation application using Docker Compose for local development.

## Prerequisites

- Docker and Docker Compose installed on your system
- PostgreSQL database running locally (outside Docker)
- Node.js 18+ (for local development without Docker)
- Java 8+ (for local development without Docker)

## Quick Start

### 1. Environment Setup

1. Copy the sample environment file:
   ```bash
   cp env.sample .env
   ```

2. Edit the `.env` file to match your local PostgreSQL configuration:
   ```bash
   # Update these values to match your local PostgreSQL setup
   DB_HOST=localhost
   DB_PORT=5432
   DB_USER=your_username
   DB_PASS=your_password
   DB_NAME=adsummarybeast
   ```

### 2. Database Setup

Since PostgreSQL is running outside Docker, ensure your local PostgreSQL instance is running and create the database:

```sql
CREATE DATABASE adsummarybeast;
```

### 3. Start the Application Stack

Run the entire application stack with a single command:

```bash
docker-compose up
```

This will start:
- **Nginx**: Reverse proxy on port 80 (http://localhost)
- **Frontend**: Next.js application (accessible via Nginx)
- **Backend**: Spring Boot application (accessible via Nginx at /api)

### 4. Development Workflow

The Docker Compose setup is configured for development with hot reload:

- **Frontend**: Code changes in `frontend/` will automatically trigger hot reload
- **Backend**: Code changes in `backend/ADSummaryBeast/` will automatically restart the Spring Boot application

## Docker Compose Commands

### Start Services
```bash
# Start all services in the background
docker-compose up -d

# Start all services with logs
docker-compose up

# Start specific service
docker-compose up frontend
docker-compose up backend
```

### Stop Services
```bash
# Stop all services
docker-compose down

# Stop and remove volumes
docker-compose down -v

# Stop and remove images
docker-compose down --rmi all
```

### View Logs
```bash
# View logs for all services
docker-compose logs

# View logs for specific service
docker-compose logs frontend
docker-compose logs backend

# Follow logs in real-time
docker-compose logs -f
```

### Rebuild Services
```bash
# Rebuild all services
docker-compose build

# Rebuild specific service
docker-compose build frontend
docker-compose build backend

# Force rebuild without cache
docker-compose build --no-cache
```

## Service Details

### Nginx Service
- **Port**: 80 (configurable via `NGINX_PORT`)
- **Role**: Reverse proxy for frontend and backend
- **Routes**:
  - `/` → Frontend (Next.js)
  - `/api/` → Backend (Spring Boot)
  - `/health` → Backend health check

### Frontend Service
- **Internal Port**: 3000
- **Hot Reload**: Enabled for development
- **Volume Mounts**: 
  - `./frontend:/app` - Source code
  - `/app/node_modules` - Node modules (preserved)
  - `/app/.next` - Next.js build cache (preserved)

### Backend Service
- **Internal Port**: 8080
- **Hot Reload**: Enabled via Gradle bootRun
- **Volume Mounts**:
  - `./backend/ADSummaryBeast:/app` - Source code
  - `/app/build` - Gradle build cache (preserved)
  - `/app/.gradle` - Gradle cache (preserved)

### Network Configuration
- **Custom Network**: `app-network` (bridge driver)
- **Internal Communication**: Services can communicate using service names

## Environment Variables

### Database Configuration
- `DB_HOST`: PostgreSQL host (default: localhost)
- `DB_PORT`: PostgreSQL port (default: 5432)
- `DB_USER`: Database username (default: postgres)
- `DB_PASS`: Database password (default: password)
- `DB_NAME`: Database name (default: adsummarybeast)

### Application Ports
- `NGINX_PORT`: Nginx service port (default: 80)
- `BACKEND_PORT`: Backend service port (default: 8080)
- `FRONTEND_PORT`: Frontend service port (default: 3000)

### Development Settings
- `NODE_ENV`: Node.js environment (default: development)
- `SPRING_PROFILES_ACTIVE`: Spring Boot profile (default: dev)
- `NEXT_PUBLIC_API_URL`: Frontend API URL (default: http://localhost/api)

## Troubleshooting

### Common Issues

1. **Port Already in Use**
   ```bash
   # Check what's using the port
   netstat -tulpn | grep :3000
   netstat -tulpn | grep :8080
   
   # Change ports in .env file
   FRONTEND_PORT=3001
   BACKEND_PORT=8081
   ```

2. **Database Connection Issues**
   - Ensure PostgreSQL is running locally
   - Verify database credentials in `.env` file
   - Check if database `adsummarybeast` exists

3. **Permission Issues**
   ```bash
   # Fix Docker permissions (Linux/Mac)
   sudo chown -R $USER:$USER ./frontend
   sudo chown -R $USER:$USER ./backend
   ```

4. **Container Build Failures**
   ```bash
   # Clean Docker cache
   docker system prune -a
   
   # Rebuild without cache
   docker-compose build --no-cache
   ```

### Logs and Debugging

```bash
# View detailed logs
docker-compose logs -f --tail=100

# Access container shell
docker-compose exec frontend sh
docker-compose exec backend sh

# Check container status
docker-compose ps
```

### Performance Optimization

1. **Docker Desktop Resources** (Windows/Mac):
   - Increase memory allocation to 4GB+
   - Increase CPU allocation to 2+

2. **Volume Performance**:
   - Use `delegated` mount option for better performance on macOS
   - Consider using Docker volumes instead of bind mounts for large projects

## Production Deployment

For production deployment, you can use the production stage of the Dockerfiles by modifying the docker-compose.yml file:

```bash
# Build and run with production configuration
docker-compose build
docker-compose up -d
```

## Additional Resources

- [Docker Compose Documentation](https://docs.docker.com/compose/)
- [Next.js Docker Deployment](https://nextjs.org/docs/deployment#docker-image)
- [Spring Boot Docker Deployment](https://spring.io/guides/gs/spring-boot-docker/) 