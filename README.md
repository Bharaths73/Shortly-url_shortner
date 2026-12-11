<div align="center">

# 🔗 Shortly — URL Shortener

**Shorten links. Track engagement. Manage URLs in one place.**

A full-stack URL shortening and link analytics platform built with Spring Boot, React, Redis, and Apache Kafka.

[![Java](https://img.shields.io/badge/Java-21-ED8B00?style=flat-square&logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?style=flat-square&logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![React](https://img.shields.io/badge/React-20232A?style=flat-square&logo=react&logoColor=61DAFB)](https://react.dev/)
[![MySQL](https://img.shields.io/badge/MySQL-4479A1?style=flat-square&logo=mysql&logoColor=white)](https://www.mysql.com/)
[![Redis](https://img.shields.io/badge/Redis-DC382D?style=flat-square&logo=redis&logoColor=white)](https://redis.io/)
[![Apache Kafka](https://img.shields.io/badge/Apache_Kafka-231F20?style=flat-square&logo=apachekafka&logoColor=white)](https://kafka.apache.org/)
[![Docker](https://img.shields.io/badge/Docker-2496ED?style=flat-square&logo=docker&logoColor=white)](https://www.docker.com/)

[🌐 Live Demo](https://shortly-hfrk.onrender.com) · [✨ Features](#features) · [📸 Screenshots](#screenshots) · [🏗️ Architecture](#system-architecture) · [🚀 Getting Started](#getting-started)

</div>

---

## 📖 Overview

Shortly is a full-stack URL shortening platform that enables users to convert long URLs into compact, shareable links, manage their shortened URLs, and monitor link engagement through an analytics dashboard.

The backend uses Redis caching to reduce repeated database lookups during redirection and Apache Kafka to process click-tracking and notification events asynchronously. The application combines a responsive React frontend with secure REST APIs, persistent storage, and cloud-hosted infrastructure.

<a name="features"></a>

## ✨ Features

| Feature | Description |
| --- | --- |
| 🔗 URL shortening | Generate unique short codes for long URLs. |
| ↪️ URL redirection | Resolve shortened links and redirect users to their original destinations. |
| 📋 Link management | Create and manage shortened URLs from a centralized dashboard. |
| 📊 Link analytics | Track link clicks and view engagement statistics. |
| 🔐 Authentication | Register and sign in using JWT-based authentication or Google OAuth 2.0. |
| 👤 Profile management | Access and manage account information. |
| ⚡ Redis caching | Cache URL mappings to reduce redundant database queries. |
| 📨 Event-driven processing | Process analytics and notification events asynchronously using Kafka. |
| 📧 Email notifications | Deliver email notifications through backend notification workflows. |
| ☁️ Cloud deployment | Containerized backend with managed caching and messaging services. |

<a name="screenshots"></a>

## 📸 Screenshots

<!-- Maintainer: Replace each placeholder below with the corresponding real screenshot. Remove the pending note after adding the image files. -->

> 📌 Screenshot files are pending. Save the actual project screenshots under `docs/screenshots/` using the filenames below to display them in this README.

### 🔐 Authentication

| Sign In | Sign Up |
| :---: | :---: |
| ![Sign in screen](docs/screenshots/login.png) | ![Sign up screen](docs/screenshots/register.png) |

### 📋 Dashboard and Link Management

![Link management dashboard](docs/screenshots/dashboard.png)

### 🔗 Create Short URL

![Create shortened URL](docs/screenshots/create-link.png)

### 📊 Link Analytics

![Link analytics dashboard](docs/screenshots/analytics.png)

## 🛠️ Technology Stack

| Layer | Technologies |
| --- | --- |
| Frontend | React, Vite, JavaScript, Tailwind CSS, shadcn/ui |
| State and server data | Redux Toolkit, TanStack Query (React Query) |
| Backend | Java 21, Spring Boot, Spring MVC, REST APIs |
| Security | Spring Security, JWT, OAuth 2.0 |
| Persistence | Spring Data JPA, Hibernate, MySQL-compatible database |
| Caching | Redis, Spring Cache |
| Messaging | Apache Kafka, Spring Kafka |
| Build tools | Maven, npm |
| Infrastructure | Docker, Render, Aiven Kafka, Upstash Redis |

<a name="system-architecture"></a>

## 🏗️ System Architecture

The following diagram provides a high-level view of the application's components and their interactions.

```mermaid
flowchart LR
    U[User] --> F[React Frontend]
    F -->|REST API| B[Spring Boot Backend]
    U -->|Short URL request| B
    B -->|Cache lookup| R[(Redis)]
    B -->|Persistent storage| D[(MySQL)]
    B -->|Publish events| K[Apache Kafka]
    K --> A[Analytics Consumer]
    K --> N[Notification Consumer]
    A --> D
    N --> E[Email Service]
    B -->|HTTP redirect| W[Destination Website]
```

### 🔄 URL Redirection Flow

1. A user opens a shortened URL.
2. The backend checks Redis for the corresponding URL mapping.
3. On a cache miss, the backend retrieves the mapping from the database and caches it for subsequent requests.
4. The backend returns an HTTP redirect to the original URL.
5. Click-tracking events are handled asynchronously through Kafka, separating analytics processing from the synchronous redirect workflow.

### ⚡ Event-Driven Processing

Kafka decouples background workloads, including click analytics and notifications, from the main request-response flow. Shortly uses five messaging topics for asynchronous event processing.

## 📁 Project Structure

```text
shortly/
├── backend/                  # Spring Boot application
│   ├── src/
│   │   └── main/
│   │       ├── java/         # Application source code
│   │       └── resources/    # Application configuration
│   └── pom.xml
├── frontend/                 # React + Vite application
│   ├── src/
│   └── package.json
├── docs/
│   └── screenshots/          # README screenshot assets (add these files)
└── README.md
```

<a name="getting-started"></a>

## 🚀 Getting Started

### 📋 Prerequisites

- JDK 21
- Maven
- Node.js and npm (use a version supported by the frontend's Vite version)
- MySQL or a compatible database
- Redis
- Apache Kafka
- Google OAuth and SMTP credentials if using those integrations

### 1. 📥 Clone the Repository

```bash
git clone https://github.com/Bharaths73/shortly.git
cd shortly
```

### 2. ⚙️ Configure the Backend

Navigate to the backend directory:

```bash
cd backend
```

Configure the following settings using the environment variables referenced in `src/main/resources/application.yaml` or the corresponding Spring Boot configuration file.

| Configuration | Purpose |
| --- | --- |
| Database connection and credentials | Store users, URLs, and analytics data. |
| Redis connection and credentials | Enable caching and rate limiting. |
| Kafka bootstrap servers and credentials | Publish and consume asynchronous events. |
| JWT signing secret | Secure token-based authentication. |
| Google OAuth client credentials | Enable Google sign-in. |
| SMTP settings | Enable email notifications. |
| Frontend origin and short URL base | Configure CORS and generated link destinations. |

Use the exact environment variable names declared in the backend configuration. Never commit passwords, signing keys, or other secrets to the repository.

Start the backend:

```bash
mvn spring-boot:run
```

### 3. 💻 Configure the Frontend

From the repository root:

```bash
cd frontend
npm ci
```

Create a `.env.local` file and configure the frontend environment variables:

```dotenv
VITE_API_BASE_URL=<local-backend-api-base-url>
VITE_OAUTH_URL=<local-backend-oauth-url>
```

Use the API prefix, OAuth endpoint, and port configured in your backend. Do not put server-side secrets in Vite environment variables, since these values are exposed to the browser.

Start the development server:

```bash
npm run dev
```

Open the local URL printed by Vite (typically `http://localhost:5173`). Ensure this origin is permitted by the backend CORS configuration.

## ☁️ Deployment

| Component | Service |
| --- | --- |
| Frontend | [Render Static Site](https://shortly-hfrk.onrender.com) |
| Backend | [Render Web Service](https://stly.onrender.com) |
| Messaging | Aiven for Apache Kafka |
| Caching | Upstash Redis |
| Database | MySQL-compatible cloud database |
| Containerization | Docker |

The frontend is built as a static Vite application and the backend is deployed as a Docker container. Service credentials and application configuration are managed through deployment environment variables.

## 💡 Engineering Highlights

- **Cache-aside lookups:** Reduce repetitive database reads for frequently accessed short URLs.
- **Asynchronous event processing:** Separate background analytics and notification workloads from API requests using Apache Kafka.
- **Secure API access:** Protect account-specific operations using Spring Security and token-based authentication.
- **Separation of concerns:** Maintain independently developed frontend and backend applications.
- **Cloud integration:** Integrate managed Kafka and Redis services with a containerized Spring Boot backend.

## 👨‍💻 Author

**Bharath S** — Full Stack Developer

[GitHub](https://github.com/Bharaths73)

---

<div align="center">

⭐ If you find this project useful, consider giving the repository a star.

</div>
