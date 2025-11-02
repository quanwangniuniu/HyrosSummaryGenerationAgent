# AI Report Summary Generation

A full-stack application for generating AI-powered report summaries with a Next.js frontend and Spring Boot backend.

## Architecture

- **Frontend**: Next.js 15 with TypeScript and Tailwind CSS
- **Backend**: Spring Boot with Java 8
- **Database**: PostgreSQL (external service)
- **Containerization**: Docker with Docker Compose for development

## Quick Start

### Prerequisites

- Docker and Docker Compose
- PostgreSQL database running locally
- Node.js 18+ (for local development)
- Java 8+ (for local development)

### Development Setup

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd ai-report-summary-generation
   ```

2. **Run the setup script**
   ```bash
   # Linux/Mac
   chmod +x scripts/setup.sh
   ./scripts/setup.sh
   
   # Windows
   scripts/setup.bat
   ```

3. **Configure environment**
   ```bash
   # Copy the sample environment file
   cp env.sample .env
   
   # Edit .env with your database credentials
   nano .env
   ```

4. **Start the application stack**
   ```bash
   docker-compose up
   ```

5. **Access the application**
   - Application: http://localhost
   - Backend API: http://localhost/api

## Project Structure

```
ai-report-summary-generation/
├── frontend/                 # Next.js frontend application
│   ├── components/          # React components
│   ├── pages/              # Next.js pages
│   ├── styles/             # CSS styles
│   └── Dockerfile          # Frontend Docker configuration
├── backend/                 # Spring Boot backend application
│   └── ADSummaryBeast/     # Main Spring Boot project
│       ├── src/            # Java source code
│       ├── build.gradle    # Gradle build configuration
│       └── Dockerfile      # Backend Docker configuration
├── nginx/                  # Nginx reverse proxy configuration
│   ├── nginx.conf         # Nginx configuration
│   └── Dockerfile         # Nginx Docker configuration
├── infra/                  # Infrastructure documentation
│   └── README.md          # Detailed setup instructions
├── scripts/                # Setup and utility scripts
├── docker-compose.yml      # Docker Compose configuration
├── env.sample             # Environment variables template
└── README.md              # This file
```

##  Development

### Hot Reload

The Docker Compose setup is configured for development with hot reload:

- **Frontend**: Code changes in `frontend/` automatically trigger hot reload
- **Backend**: Code changes in `backend/ADSummaryBeast/` automatically restart the Spring Boot application

### Useful Commands

```bash
# Start all services
docker-compose up

# Start services in background
docker-compose up -d

# View logs
docker-compose logs -f

# Stop services
docker-compose down

# Rebuild services
docker-compose build

# Access container shell
docker-compose exec frontend sh
docker-compose exec backend sh
```

## Services

### Nginx (Reverse Proxy)
- **Port**: 80
- **Features**: Reverse proxy, load balancing, routing
- **Routes**: Frontend (/) and Backend (/api)

### Frontend (Next.js)
- **Internal Port**: 3000
- **Features**: React 19, TypeScript, Tailwind CSS
- **Hot Reload**: Enabled

### Backend (Spring Boot)
- **Internal Port**: 8080
- **Features**: Java 8, Spring Boot, Gradle
- **Hot Reload**: Enabled via Gradle bootRun

### Database (PostgreSQL)
- **External Service**: Running outside Docker
- **Default Port**: 5432
- **Database**: adsummarybeast

## Documentation

- [Infrastructure Setup Guide](infra/README.md) - Detailed Docker Compose instructions
- [Frontend Documentation](frontend/README.md) - Next.js application details
- [Backend Documentation](backend/ADSummaryBeast/README.md) - Spring Boot application details

## Troubleshooting

### Common Issues

1. **Port conflicts**: Change ports in `.env` file
2. **Database connection**: Ensure PostgreSQL is running and credentials are correct
3. **Permission issues**: Check Docker permissions and file ownership
4. **Build failures**: Clean Docker cache with `docker system prune -a`

### Getting Help

- Check the [Infrastructure Setup Guide](infra/README.md) for detailed troubleshooting
- Review Docker and Docker Compose logs: `docker-compose logs -f`
- Ensure all prerequisites are installed and configured

## License

## Contributing
