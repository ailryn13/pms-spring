# CampusConnect - Placement Management System

A multi-tenant SaaS placement management system built with React (frontend) and Spring Boot (backend).

## Prerequisites

- **Node.js** (v18 or higher) - for frontend
- **Java 21** - for backend
- **Maven 3.9+** - for backend build
- **PostgreSQL 15+** - for database

## Setup Instructions

### 1. Install Tailwind CSS IntelliSense Extension (Recommended)

To avoid CSS linting warnings for Tailwind directives:

1. Open VS Code Extensions (`Ctrl+Shift+P` → "Extensions: Install Extensions")
2. Search for **"Tailwind CSS IntelliSense"** (ID: `bradlc.vscode-tailwindcss`)
3. Install the extension
4. Reload VS Code window (`Ctrl+Shift+P` → "Developer: Reload Window")

### 2. Backend Setup (Spring Boot)

```powershell
# Navigate to backend directory
cd backend-spring

# Run with Maven (development mode with H2 in-memory database)
mvn spring-boot:run -Dspring-boot.run.profiles=local

# OR run with PostgreSQL (requires PostgreSQL running)
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

The backend API will be available at: http://localhost:8081/api

### 3. Frontend Setup

```powershell
# Navigate to frontend directory
cd frontend

# Install dependencies
npm install --legacy-peer-deps

# Start the development server
npm start
```

The frontend will be available at: http://localhost:3000

### 4. Database Setup

#### Option 1: H2 In-Memory (Development - Default)
No setup required! The `local` profile uses H2 in-memory database.
- Access H2 Console: http://localhost:8081/h2-console
- JDBC URL: `jdbc:h2:mem:campusconnect`
- Username: `sa`
- Password: (leave blank)

#### Option 2: PostgreSQL (Production-like)

```powershell
# Using Docker
docker-compose up -d postgres

# OR install PostgreSQL and create database
psql -U postgres
CREATE DATABASE campusconnect;
```

## Getting Started

### Quick Start (All Services)

```powershell
# Start all services with Docker Compose
docker-compose --profile full up -d

# OR use the batch files (Windows)
start-all.bat
```

## Default Credentials

**Note**: For security, no default super admin credentials exist in the database.
- Super Admin must be created manually
- Refer to [backend-spring/README.md](backend-spring/README.md) for super admin creation instructions

## Features

- **Job Posting Management**: Create, view, and delete job postings
- **Moderator Management**: Add, view, activate/deactivate moderators
- **Eligibility Criteria**: Set academic requirements for job postings
- **Role Requirements**: Define skill requirements for positions

## Troubleshooting

### CSS Warnings (@tailwind/@apply)

If you see warnings about unknown at-rules (`@tailwind`, `@apply`), either:
- Install the Tailwind CSS IntelliSense extension (recommended)
- Or reload VS Code window to apply workspace settings

These warnings don't affect functionality—Tailwind processes correctly during build.
