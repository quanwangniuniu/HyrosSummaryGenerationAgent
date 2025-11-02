# ELEC5619_Practical05_Group_10-Ads Report Summary Generation

## Project Overview

Marketing teams and media buyers face significant challenges when working with raw advertising performance reports exported from platforms such as Hyros. These reports often contain large volumes of data, which makes it difficult to quickly identify key trends, actionable insights, and potential issues. Manually analyzing these reports is time-consuming and prone to errors, delaying decision-making and impacting campaign effectiveness.

The Ads Report Summary Generation project addresses this problem by offering a fully automated platform that streamlines report processing and analysis. The system enables users to upload reports in CSV, TSV, or Excel formats, validates the data for completeness and accuracy, and automatically extracts relevant performance metrics. Using AI-driven technology, the platform generates natural-language summaries and visualizations, presenting insights in a clear, actionable format.

The overarching goal of the project is to enhance decision-making efficiency and accuracy for marketing professionals by transforming complex ad data into meaningful summaries. By centralizing data processing, visualization, and reporting in one self-hosted system, the platform reduces manual effort, accelerates analysis, and provides a consistent and reliable overview of advertising performance.

## Table of Contents

- [Technologies & Dependencies](#technologies--dependencies)
- [Working Functionalities](#working-functionalities)
- [Quick Start Guide](#quick-start-guide)
- [Project Structure](#project-structure)
- [API Documentation](#api-documentation)
- [Development](#development)
- [Team Roles](#team-roles-and-responsibilities)

---

## Technologies & Dependencies

### Frontend Dependencies

#### Production Dependencies
| Package | Version | Purpose |
|---------|---------|---------|
| `next` | 15.4.6 | Next.js React framework |
| `react` | 19.1.0 | React UI library |
| `react-dom` | 19.1.0 | React DOM rendering |
| `chart.js` | ^4.5.1 | Chart visualization library |
| `react-chartjs-2` | ^5.3.0 | React wrapper for Chart.js |

#### Development Dependencies
| Package | Version | Purpose |
|---------|---------|---------|
| `typescript` | ^5 | TypeScript language support |
| `@types/node` | ^20 | Node.js type definitions |
| `@types/react` | ^19.1.12 | React type definitions |
| `@types/react-dom` | ^19.1.9 | React DOM type definitions |
| `tailwindcss` | ^4 | Utility-first CSS framework |
| `@tailwindcss/postcss` | ^4 | PostCSS plugin for Tailwind |
| `eslint` | ^9 | JavaScript/TypeScript linter |
| `eslint-config-next` | 15.4.6 | Next.js ESLint configuration |
| `prettier` | ^3.0.0 | Code formatter |
| `@eslint/eslintrc` | ^3 | ESLint configuration utilities |

### Backend Dependencies

#### Core Framework
| Dependency | Version | Purpose |
|------------|---------|---------|
| `org.springframework.boot:spring-boot-starter-web` | 2.7.18 | Spring Boot Web framework |
| `org.springframework.boot:spring-boot-starter-webflux` | 2.7.18 | Reactive web support |
| `org.springframework.boot:spring-boot-starter-actuator` | 2.7.18 | Production monitoring and metrics |
| `org.springframework.boot:spring-boot-starter-data-jpa` | 2.7.18 | Spring Data JPA for database access |
| `org.springframework.boot:spring-boot-starter-tomcat` | 2.7.18 | Embedded Tomcat server |

#### Database & Migration
| Dependency | Version | Purpose |
|------------|---------|---------|
| `org.postgresql:postgresql` | 42.5.4 | PostgreSQL JDBC driver |
| `org.flywaydb:flyway-core` | Latest | Database migration tool |
| `com.vladmihalcea:hibernate-types-52` | 2.21.1 | Hibernate custom types |

#### Data Processing & File Handling
| Dependency | Version | Purpose |
|------------|---------|---------|
| `com.opencsv:opencsv` | 5.7.1 | CSV file parsing |
| `com.itextpdf:itextpdf` | 5.5.13.3 | PDF generation |
| `org.apache.pdfbox:pdfbox` | 2.0.29 | PDF document manipulation |
| `org.jfree:jfreechart` | 1.5.5 | Chart generation |

#### Security & Authentication
| Dependency | Version | Purpose |
|------------|---------|---------|
| `io.jsonwebtoken:jjwt-api` | 0.11.5 | JWT token API |
| `io.jsonwebtoken:jjwt-impl` | 0.11.5 | JWT implementation |
| `io.jsonwebtoken:jjwt-jackson` | 0.11.5 | JWT JSON processing |

#### Payment Integration
| Dependency | Version | Purpose |
|------------|---------|---------|
| `com.stripe:stripe-java` | 24.22.0 | Stripe payment gateway integration |

#### API Documentation
| Dependency | Version | Purpose |
|------------|---------|---------|
| `org.springdoc:springdoc-openapi-ui` | 1.7.0 | OpenAPI/Swagger documentation |

#### JSON Processing
| Dependency | Version | Purpose |
|------------|---------|---------|
| `com.fasterxml.jackson.datatype:jackson-datatype-jsr310` | Latest | Java 8 time API support |
| `com.fasterxml.jackson.datatype:jackson-datatype-jdk8` | Latest | Java 8 types support |

#### Development Tools
| Dependency | Version | Purpose |
|------------|---------|---------|
| `org.projectlombok:lombok` | Latest | Code generation (getters, setters, etc.) |
| `org.springframework.boot:spring-boot-devtools` | 2.7.18 | Development hot reload |
| `org.springframework.boot:spring-boot-configuration-processor` | 2.7.18 | Configuration metadata |

#### Testing Dependencies
| Dependency | Version | Purpose |
|------------|---------|---------|
| `org.springframework.boot:spring-boot-starter-test` | 2.7.18 | Spring Boot test support |
| `org.springframework.restdocs:spring-restdocs-mockmvc` | Latest | API documentation generation |
| `org.testcontainers:junit-jupiter` | 1.19.3 | Integration testing containers |
| `org.testcontainers:postgresql` | 1.19.3 | PostgreSQL test container |
| `org.mockito:mockito-inline` | 4.11.0 | Mocking framework |
| `org.junit.platform:junit-platform-launcher` | Latest | JUnit Platform launcher |
| `org.jacoco:jacoco` | 0.8.12 | Code coverage tool |

#### Build Tools
| Plugin | Version | Purpose |
|--------|---------|---------|
| `org.springframework.boot` | 2.7.18 | Spring Boot Gradle plugin |
| `io.spring.dependency-management` | 1.0.15.RELEASE | Dependency management |
| `org.asciidoctor.jvm.convert` | 3.3.2 | Asciidoctor documentation |

### Runtime & Infrastructure

| Technology | Version | Purpose |
|------------|---------|---------|
| **Java** | 8 | Backend runtime |
| **Node.js** | 18+ | Frontend runtime |
| **PostgreSQL** | 15 | Database |
| **Docker** | Latest | Containerization |
| **Docker Compose** | Latest | Multi-container orchestration |
| **Nginx** | Latest | Reverse proxy and load balancer |
| **Gradle** | 7.0+ | Backend build tool |
| **npm** | Latest | Frontend package manager |

---

## Working Functionalities

### 🔐 Authentication & User Management

- **User Registration** (`/signup`)
  - New user account creation
  - Email and password validation
  - User profile initialization

- **User Login** (`/signin`, `/login`)
  - JWT-based authentication
  - Session management
  - Cookie-based token storage

- **User Profile** (`/profile`)
  - Profile information viewing and editing
  - Account settings management
  - Password updates

- **JWT Token Management**
  - Token generation and validation
  - Token refresh mechanism
  - Secure authentication flow

### 📊 Dashboard & Analytics

- **Main Dashboard** (`/dashboard`)
  - Overview of key metrics
  - Quick access to recent reports and summaries
  - Performance indicators

- **Analytics Dashboard** (`/dashboard/analytics`)
  - Interactive charts and visualizations
  - Performance metrics analysis
  - Trend analysis with Chart.js
  - Data filtering and comparison

### 📋 Report Management

- **Report Upload** (`/reports/upload`)
  - Multi-format file upload (CSV, TSV, Excel)
  - Report metadata input (name, industry, description, date range)
  - File validation
  - Auto-processing option

- **Report Validation** (`/reports/validation`)
  - Data completeness checks
  - Field validation
  - Error reporting and correction suggestions
  - Required field verification

- **Report List** (`/reports/list`)
  - View all uploaded reports
  - Report filtering and sorting
  - Report details and status
  - Report deletion

- **Report Processing**
  - Automated data extraction
  - Metric calculation (CPC, CTR, ROI, conversions)
  - Data normalization
  - Report storage and retrieval

### 🤖 AI Summary Generation

- **Summary Generation** (`/dashboard/summary/generate`)
  - AI-powered summary creation from reports
  - Customizable summary templates
  - Token-based access control
  - Streaming AI responses via Dify integration

- **Summary Library** (`/dashboard/summary/library`)
  - Browse all generated summaries
  - Summary search and filtering
  - Summary management
  - Quick access to recent summaries

- **Summary Viewing** (`/dashboard/summary/view`, `/dashboard/summary/summaryId/[id]`)
  - Detailed summary display
  - Interactive summary reading
  - Summary metadata
  - Related reports linking

- **Summary Templates** (`/dashboard/summary/templates`)
  - Template management
  - Custom template creation
  - Template-based summary generation
  - Organization-specific templates

- **AI Conversation Logs** (`/ai/conversations`)
  - View AI conversation history
  - Conversation details and status tracking
  - Usage monitoring

### 💳 Subscription & Payment

- **Subscription Plans** (`/subscription/plans`)
  - View available subscription tiers
  - Plan comparison
  - Feature access levels

- **Billing Management** (`/subscription/billing`)
  - Payment method management
  - Invoice viewing
  - Billing history
  - Stripe integration

- **Usage Tracking** (`/subscription/usage`)
  - Token usage monitoring
  - Usage statistics
  - Consumption tracking
  - Token wallet balance

- **Token Management**
  - Token wallet creation and management
  - Token purchase through Stripe
  - Token transaction history
  - Token balance tracking

### 👥 Collaboration & Sharing

- **Share Links** (`/share/[token]`)
  - Secure share link generation
  - Public summary sharing
  - Link expiration management
  - Link revocation

- **Workspace Management** (`/collaboration/workspace`)
  - Organization workspace setup
  - Team member management
  - Access control

- **Team Collaboration** (`/collaboration/team`)
  - Team member invitations
  - Role management
  - Team activity tracking

- **Sharing Management** (`/collaboration/sharing`)
  - Share link management
  - Shared content tracking
  - Permission management

### 📄 Export & Download

- **PDF Export**
  - Summary export to PDF
  - Custom PDF generation
  - Report PDF export
  - Professional formatting

- **Document Export**
  - Word document export
  - CSV data export
  - Image export
  - Multiple format support

### 🔍 Additional Features

- **Search & Filtering**
  - Full-text search across reports and summaries
  - Advanced filtering options
  - Date range filtering

- **Audit Logging**
  - System activity tracking
  - User action logging
  - Audit event history

- **Insights Generation**
  - Automated insights extraction
  - Trend identification
  - Anomaly detection

- **Comments System**
  - Collaborative commenting on summaries
  - Thread discussions
  - Comment management

---

## Quick Start Guide

### Prerequisites

Before you begin, ensure you have the following installed:

- **Docker** (version 20.10+) and **Docker Compose** (version 1.29+)
- **PostgreSQL 15** (running locally or accessible)
- **Node.js 18+** (for local frontend development)
- **Java 8+** (for local backend development)
- **Git**

### Method 1: Docker Compose (Recommended)

This is the easiest way to run the entire application stack.

#### Step 1: Clone the Repository

```bash
git clone <repository-url>
cd ai-report-summary-generation
```

#### Step 2: Configure Environment Variables

```bash
# Copy the sample environment file
cp env.sample .env

# Edit .env with your configuration
# Windows: notepad .env
# Linux/Mac: nano .env
```

Update the following variables in `.env`:
- `DB_HOST`: Your PostgreSQL host (use `postgres` if running in Docker)
- `DB_PORT`: PostgreSQL port (default: 5432)
- `DB_USER`: PostgreSQL username (default: postgres)
- `DB_PASS`: PostgreSQL password
- `DB_NAME`: Database name (default: adsummarybeast)
- `STRIPE_API_KEY`: Your Stripe API key
- `STRIPE_WEBHOOK_SECRET`: Your Stripe webhook secret

#### Step 3: Start the Application Stack

```bash
# Start all services
docker-compose up

# Or run in detached mode
docker-compose up -d
```

#### Step 4: Access the Application

Once all containers are running:

- **Frontend Application**: http://localhost
- **Backend API**: http://localhost/api
- **Nginx Proxy**: http://localhost (routes to frontend and backend)
- **pgAdmin** (if enabled): http://localhost:5050

#### Step 5: Verify the Setup

```bash
# Check running containers
docker-compose ps

# View logs
docker-compose logs -f

# Check specific service logs
docker-compose logs -f backend
docker-compose logs -f frontend
```

### Method 2: Local Development (Without Docker)

For developers who want to run services locally.

#### Frontend Setup

```bash
cd frontend

# Install dependencies
npm install

# Run development server
npm run dev

# The frontend will be available at http://localhost:3000
```

#### Backend Setup

```bash
cd backend/ADSummaryBeast

# Make gradlew executable (Linux/Mac)
chmod +x gradlew

# Build the project
./gradlew build

# Run the application
./gradlew bootRun

# The backend will be available at http://localhost:8080
```

#### Database Setup

1. Ensure PostgreSQL 15 is running
2. Create the database:
   ```sql
   CREATE DATABASE adsummarybeast;
   ```
3. Update `backend/ADSummaryBeast/src/main/resources/application.yml` with your database credentials

### Common Commands

#### Docker Compose Commands

```bash
# Start services
docker-compose up

# Start in background
docker-compose up -d

# Stop services
docker-compose down

# Stop and remove volumes
docker-compose down -v

# Rebuild services
docker-compose build

# View logs
docker-compose logs -f

# Restart a specific service
docker-compose restart backend

# Execute commands in container
docker-compose exec backend sh
docker-compose exec frontend sh
```

#### Frontend Commands

```bash
cd frontend

# Development
npm run dev

# Production build
npm run build

# Start production server
npm run start

# Linting
npm run lint

# Format code
npm run format

# Check formatting
npm run format:check
```

#### Backend Commands

```bash
cd backend/ADSummaryBeast

# Build
./gradlew build

# Run
./gradlew bootRun

# Run tests
./gradlew test

# Generate test coverage
./gradlew jacocoTestReport

# View coverage report
# Open: build/jacocoHtml/index.html
```

### Troubleshooting

#### Port Conflicts

If ports 80, 3000, or 8080 are already in use:

```bash
# Edit docker-compose.yml or .env to change ports
NGINX_PORT=8080
FRONTEND_PORT=3001
BACKEND_PORT=8081
```

#### Database Connection Issues

1. Verify PostgreSQL is running:
   ```bash
   # Check PostgreSQL status
   pg_isready
   ```

2. Verify credentials in `.env` file

3. Check database exists:
   ```sql
   \l  -- List databases (psql)
   ```

#### Container Issues

```bash
# Rebuild containers
docker-compose build --no-cache

# Remove all containers and rebuild
docker-compose down -v
docker-compose up --build
```

#### Frontend Build Issues

```bash
cd frontend
rm -rf node_modules .next
npm install
npm run build
```

#### Backend Build Issues

```bash
cd backend/ADSummaryBeast
./gradlew clean
./gradlew build
```

---

## Project Structure

```
ai-report-summary-generation/
├── frontend/                    # Next.js frontend application
│   ├── components/              # React components
│   │   ├── AppLayout.tsx        # Main app layout
│   │   ├── Layout.tsx           # Page layout wrapper
│   │   ├── ProtectedRoute.tsx   # Route protection
│   │   └── Sidebar.tsx          # Navigation sidebar
│   ├── pages/                   # Next.js pages (routes)
│   │   ├── dashboard/           # Dashboard pages
│   │   ├── reports/             # Report management
│   │   ├── collaboration/      # Collaboration features
│   │   ├── subscription/        # Payment & subscriptions
│   │   └── ai/                  # AI conversation logs
│   ├── styles/                  # CSS modules and global styles
│   ├── utils/                   # Utility functions
│   ├── hooks/                   # React hooks
│   ├── context/                 # React context providers
│   ├── public/                  # Static assets
│   ├── Dockerfile               # Frontend Docker config
│   └── package.json             # Frontend dependencies
│
├── backend/                      # Backend application
│   └── ADSummaryBeast/          # Spring Boot project
│       ├── src/
│       │   ├── main/
│       │   │   ├── java/        # Java source code
│       │   │   │   └── com/adsummarybeast/adsummarybeast/
│       │   │   │       ├── controller/    # REST controllers
│       │   │   │       ├── service/      # Business logic
│       │   │   │       ├── repository/   # Data access layer
│       │   │   │       ├── model/        # Entity models
│       │   │   │       ├── dto/          # Data transfer objects
│       │   │   │       ├── security/     # Security configuration
│       │   │   │       └── web/          # Exception handlers
│       │   │   └── resources/
│       │   │       ├── application.yml    # Application config
│       │   │       └── db/              # Database scripts
│       │   └── test/                    # Test files
│       ├── build.gradle                 # Gradle build config
│       └── Dockerfile                   # Backend Docker config
│
├── nginx/                        # Nginx configuration
│   ├── nginx.conf               # Nginx config
│   └── Dockerfile               # Nginx Docker config
│
├── .github/                      # GitHub Actions CI/CD
│   └── workflows/
│       └── ci.yml               # CI/CD pipeline
│
├── scripts/                     # Utility scripts
├── docker-compose.yml           # Docker Compose configuration
├── env.sample                   # Environment variables template
└── README.md                    # This file
```

---

## API Documentation

### Base URL
- Development: `http://localhost/api`
- Production: Configure via environment variables

### Main API Endpoints

#### Authentication
- `POST /api/auth/register` - User registration
- `POST /api/auth/login` - User login
- `POST /api/auth/logout` - User logout
- `GET /api/auth/me` - Get current user

#### Reports
- `POST /api/reports/upload` - Upload report file
- `GET /api/reports` - List all reports
- `GET /api/reports/{id}` - Get report details
- `DELETE /api/reports/{id}` - Delete report

#### Summaries
- `GET /api/summaries` - List all summaries
- `GET /api/summaries/{id}` - Get summary details
- `POST /api/summaries` - Create summary
- `PUT /api/summaries/{id}` - Update summary
- `DELETE /api/summaries/{id}` - Delete summary

#### Templates
- `GET /api/templates` - List all templates
- `GET /api/templates/org/{orgId}` - Get organization templates
- `POST /api/templates` - Create template

#### Share Links
- `GET /api/share-links` - List share links
- `POST /api/share-links` - Create share link
- `GET /api/share-links/{token}` - Get share link details
- `PUT /api/share-links/{id}/revoke` - Revoke share link

#### Payments & Subscriptions
- `POST /api/payments/create-checkout-session` - Create Stripe checkout
- `POST /api/payments/webhook` - Stripe webhook handler
- `GET /api/token-wallet` - Get token wallet balance
- `GET /api/token-wallet/transactions` - Get transaction history

#### AI Conversations
- `GET /api/ai/conversations` - List conversations
- `GET /api/ai/conversations/{id}` - Get conversation details

#### PDF & Export
- `GET /api/pdf/summary/{id}` - Export summary as PDF
- `GET /api/pdf/report/{id}` - Export report as PDF

For detailed API documentation, visit `/api/swagger-ui.html` when the application is running (if Swagger is enabled).

---

## Development

### Hot Reload

The Docker Compose setup supports hot reload for both frontend and backend:

- **Frontend**: Changes in `frontend/` automatically trigger Next.js hot reload
- **Backend**: Changes in `backend/ADSummaryBeast/` automatically restart Spring Boot via Gradle bootRun

### Running Tests

#### Frontend Tests
```bash
cd frontend
npm run lint        # ESLint checks
npm run format:check  # Prettier checks
```

#### Backend Tests
```bash
cd backend/ADSummaryBeast
./gradlew test                      # Run all tests
./gradlew jacocoTestReport          # Generate coverage
./gradlew check                     # Run tests with coverage verification
```

View coverage report: `backend/ADSummaryBeast/build/jacocoHtml/index.html`

### Code Quality

- **Frontend**: ESLint + Prettier
- **Backend**: Checkstyle (if configured) + JaCoCo coverage
- **CI/CD**: Automated testing via GitHub Actions

### Environment Variables

Key environment variables (see `env.sample`):

- `DB_HOST`, `DB_PORT`, `DB_USER`, `DB_PASS`, `DB_NAME` - Database configuration
- `STRIPE_API_KEY`, `STRIPE_WEBHOOK_SECRET` - Payment integration
- `NEXT_PUBLIC_API_URL` - Frontend API endpoint
- `SPRING_PROFILES_ACTIVE` - Spring profile (dev/prod)

---

## Team Roles and Responsibilities

### Backend Team

- **James Jovanovski** – Designed the backend architecture, focusing on system stability and scalability. He coordinated integration with the database and frontend APIs to ensure smooth communication. His work provides a solid foundation for the platform's core operations.

- **Guangrui Li** – Managed the database, including data storage, retrieval, and validation. He ensured that large volumes of report data are handled efficiently and securely. His role guarantees accurate and reliable analytics for the platform.

- **Cyrus Cao** – Implemented the AI agent that generates summaries and analyzes performance metrics. He tuned the models to produce readable, accurate insights. His work allows the system to automatically convert raw data into clear narratives.

### Frontend Team

- **Guorui Li** – Led frontend development, coordinating the implementation of user interfaces and dashboards. He ensured that features like report upload, visualization, and export work smoothly. His role connects the user experience with the backend functionality.

- **Guoyao Yue** – Focused on designing AI-driven summaries and integrating them into the frontend. She ensured that the narratives and visualizations are presented clearly and interactively. Her work improves how users interpret and act on the report data.

Each team member collaborated closely to ensure that both backend and frontend components function stably, providing a reliable and efficient platform.

---

## Additional Information

- **Jira Board:** [Jira Board](https://elec56190510.atlassian.net/jira/software/projects/SCRUM/boards/1)
- **GitHub Actions:** Automated CI/CD pipeline for testing and deployment
- **Documentation:**
  - [Frontend README](frontend/README.md)
  - [Backend README](backend/ADSummaryBeast/README.md)
  - [Infrastructure Guide](infra/README.md)
  - [Get Started Guide](GetStarted.md)

---
