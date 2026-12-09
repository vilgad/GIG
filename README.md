# GIG - Enterprise Task & Project Management System 🚀

[![Live API](https://img.shields.io/badge/Live-API-brightgreen)](https://gig-n26f.onrender.com)
[![API Documentation](https://img.shields.io/badge/API-Documentation-blue)](https://gig-n26f.onrender.com/swagger-ui/index.html)
[![Java](https://img.shields.io/badge/Java-21-orange)](https://openjdk.org/projects/jdk/21/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5-brightgreen)](https://spring.io/projects/spring-boot)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

## 📋 Overview

GIG (Get It Going) is a comprehensive enterprise-level project and task management system built with Spring Boot. The system provides robust features for project tracking, task management, team collaboration, and integrations with email, calendar, and Telegram services.

This full-stack application demonstrates modern software architecture patterns, security best practices, and seamless third-party integrations, making it ideal for enterprise environments requiring efficient project coordination and team collaboration.

## ✨ Key Features

### 🗂️ Project Management
- **Project CRUD Operations** - Create, update, and manage projects with detailed metadata
- **Status Tracking** - Real-time project status monitoring and priority management
- **File Attachments** - Secure file upload and management system
- **Access Control** - Role-based permissions for project visibility and management

### ✅ Task Management
- **Task Lifecycle Management** - Complete task creation, assignment, and tracking workflow
- **Priority System** - Hierarchical task prioritization with status indicators
- **Progress Monitoring** - Real-time task progress tracking and reporting
- **File Integration** - Attach documents and resources directly to tasks

### 👥 Team Collaboration
- **Interactive Comments** - Rich comment system with @mention functionality
- **Smart Notifications** - Automated user notifications for relevant updates
- **Role-Based Access** - Three-tier permission system (Admin, Manager, User)
- **Profile Management** - Comprehensive user profile and preferences management

### 🔗 External Integrations
- **Email Service** - Automated email notifications and communications
- **Calendar Integration** - Seamless scheduling and deadline management
- **Telegram Bot** - Real-time updates via Telegram messaging
- **File Storage** - Robust file attachment and storage handling

### 🔐 Security & Authentication
- **JWT Authentication** - Secure token-based authentication system
- **Role-Based Authorization** - Granular permission control across all endpoints
- **Password Security** - Advanced password management and encryption
- **API Security** - Comprehensive endpoint protection and validation

## 🛠️ Tech Stack

### Backend Architecture
- **Java 21** - Latest LTS version with modern language features
- **Spring Boot 3.5** - Enterprise-grade application framework
- **Spring Security** - Authentication and authorization framework
- **Spring Data JPA** - Database abstraction and ORM
- **Maven** - Dependency management and build automation

### Documentation & Quality Assurance
- **OpenAPI 3.0 (Swagger)** - Interactive API documentation
- **Exception Handling** - Comprehensive error management system
- **Response Standardization** - Consistent API response patterns
- **Logging & Monitoring** - Production-ready logging implementation

### External Service Integrations
- **SMTP Email Service** - Automated email communications
- **Calendar APIs** - Schedule and deadline management
- **Telegram Bot API** - Real-time messaging and notifications
- **Cloud File Storage** - Scalable file attachment system

## 🌐 Live Documentation

**🔗 Interactive API Documentation**: [https://gig-n26f.onrender.com/swagger-ui/index.html](https://gig-n26f.onrender.com/swagger-ui/index.html)

The complete API documentation is available through Swagger UI, featuring:
- Interactive endpoint testing
- Request/response examples
- Authentication flow demonstration
- Schema definitions and validation rules

## 📊 API Endpoints

### 🔐 Authentication
```http
POST /api/v1/auth/login          # User authentication
POST /api/v1/auth/register       # New user registration
```

### 🗂️ Project Management
```http
GET    /api/v1/projects          # Retrieve all projects
POST   /api/v1/projects          # Create new project
PUT    /api/v1/projects/{id}     # Update existing project
DELETE /api/v1/projects/{id}     # Delete project
```

### ✅ Task Operations
```http
GET    /api/v1/tasks             # Get all tasks
POST   /api/v1/tasks             # Create new task
PUT    /api/v1/tasks/{id}        # Update task details
DELETE /api/v1/tasks/{id}        # Remove task
```

### 💬 Comment System
```http
POST   /api/v1/comments/private/create-comment     # Add new comment
DELETE /api/v1/comments/private/delete-comment     # Remove comment
GET    /api/v1/comments/public/get-mentioned-users # Get @mentioned users
GET    /api/v1/comments/public/get-task-comments   # Retrieve task comments
GET    /api/v1/comments/public/get-user-comments   # Get user's comments
```

## 🏗️ Project Architecture

```
src/main/java/com/snippet/gig/
├── controller/          # REST API controllers & request handling
├── service/            # Business logic and core functionality
├── repository/         # Data access layer and database operations
├── entity/            # JPA entities and domain models
├── security/          # Authentication and authorization config
├── dto/              # Data transfer objects for API communication
├── exception/        # Custom exception handling and error management
└── utils/            # Utility classes and helper functions
```

## 🚀 Setup & Installation

### Prerequisites
- **JDK 21** or higher
- **Maven 3.6+** for dependency management
- **IDE** (IntelliJ IDEA recommended)
- **Database** (PostgreSQL/MySQL for production)

### Quick Start Guide

1. **Clone the Repository**
   ```bash
   git clone https://github.com/vilgad/GIG.git
   cd GIG
   ```

2. **Configure Application Properties**
   ```bash
   # Update src/main/resources/application.yml with your configurations
   # Database credentials, email settings, API keys, etc.
   ```

3. **Build and Run**
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```

4. **Access the Application**
   - **Local API**: `http://localhost:8080`
   - **Swagger Documentation**: `http://localhost:8080/swagger-ui/index.html`

## 🔧 Configuration

### Database Configuration
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/gig_db
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
  jpa:
    hibernate:
      ddl-auto: update
```

### Security Configuration
```yaml
jwt:
  secret: ${JWT_SECRET}
  expiration: 86400000
```

### External Services
```yaml
email:
  smtp:
    host: ${SMTP_HOST}
    port: 587
    username: ${EMAIL_USERNAME}
    password: ${EMAIL_PASSWORD}

telegram:
  bot:
    token: ${TELEGRAM_BOT_TOKEN}
```

## 🏆 Key Technical Highlights

### Scalable Architecture
- **Layered Architecture** - Clear separation of concerns with controller, service, and repository layers
- **DTO Pattern** - Clean API contracts with data transfer objects
- **Exception Handling** - Centralized error management with custom exceptions
- **Response Standardization** - Consistent API response format across all endpoints

### Security Best Practices
- **JWT Implementation** - Stateless authentication with secure token management
- **Role-Based Access Control** - Granular permissions with Admin, Manager, and User roles
- **Input Validation** - Comprehensive request validation and sanitization
- **CORS Configuration** - Secure cross-origin request handling

### Integration Excellence
- **Email Automation** - SMTP integration for notifications and communications
- **Calendar Synchronization** - Seamless scheduling with external calendar services
- **Telegram Bot** - Real-time notifications via Telegram API
- **File Management** - Robust file upload and storage system

### Code Quality & Maintainability
- **Clean Code Principles** - Readable, maintainable, and well-documented codebase
- **Design Patterns** - Repository pattern, DTO pattern, and dependency injection
- **Error Handling** - Comprehensive exception management with meaningful error messages
- **API Documentation** - Complete OpenAPI specification with interactive testing

## 🚀 Deployment

The application is deployed on **Render**

**🌐 Live Application**: [https://gig-n26f.onrender.com](https://gig-n26f.onrender.com)

## ⚠️ Known Limitations

- **In-Memory Login Rate Limiting:** Failed login attempts are tracked in an in-memory `ConcurrentHashMap` (`LoginAttemptService`), so counters reset on app restarts (or Render free-tier sleep) and are not shared across multiple instances. In a multi-instance production deployment, this would be backed by Redis or Bucket4j.
- **Username Lockout Trade-off:** Because failed attempts are keyed by username (including unknown usernames to avoid username enumeration), an attacker can intentionally submit 5 wrong passwords for a victim's username and lock that account for 15 minutes (`429 Too Many Requests`). This is a standard trade-off of per-username lockout designs.
- **LoginRequest `email` Field Quirk:** `LoginRequest` names its identifier field `email`, even though the authentication lookup expects the user's `username`. Kept as-is to avoid breaking existing frontend clients.

## 🤝 About This Project

This project demonstrates enterprise-level development skills and modern software architecture patterns. It showcases proficiency in Java 21, Spring Boot ecosystem, API design, security implementation, and third-party integrations.

The application is built with production-ready features including JWT authentication, role-based authorization, comprehensive error handling, and seamless external service integrations.

## 📞 Contact

**Rohit Gupta** - [rohitgupta16685@gmail.com](mailto:rohitgupta16685@gmail.com) - [GitHub Profile](https://github.com/vilgad)

**Live API Documentation**: [https://gig-n26f.onrender.com/swagger-ui/index.html](https://gig-n26f.onrender.com/swagger-ui/index.html)

---

⭐ **Interested in discussing this project or potential collaborations? Feel free to reach out!**

## 📝 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.
