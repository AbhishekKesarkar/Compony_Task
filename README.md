# Store Rating Platform

Full-stack web application for the FullStack Intern Coding Challenge.

## Tech Stack
- **Backend**: Spring Boot 3 (Java 17), Spring Security with JWT, Spring Data JPA
- **Database**: PostgreSQL
- **Frontend**: React (React Router, Axios)

## Features
- Single login system with role-based access: System Administrator, Normal User, Store Owner
- Normal user signup with validation (name, email, address, password)
- Store browsing, search by name/address, 1-5 star rating submission and modification
- Admin dashboard (total users, stores, ratings), user/store creation, filtering, sorting
- Store owner dashboard showing raters and average rating
- Password update for all roles
- Form validations:
  - Name: 20-60 characters
  - Address: max 400 characters
  - Password: 8-16 chars, 1 uppercase letter, 1 special character
  - Email: standard email format

## Database Schema

### `users`
| Column     | Type         | Notes                                  |
|------------|--------------|-----------------------------------------|
| id         | BIGINT PK    | auto-increment                          |
| name       | VARCHAR(60)  | not null                                |
| email      | VARCHAR(255) | unique, not null                       |
| password   | VARCHAR      | bcrypt hash                            |
| address    | VARCHAR(400) | not null                                |
| role       | VARCHAR(20)  | SYSTEM_ADMIN / NORMAL_USER / STORE_OWNER |
| created_at | TIMESTAMP    |                                          |
| updated_at | TIMESTAMP    |                                          |

### `stores`
| Column     | Type         | Notes                              |
|------------|--------------|-------------------------------------|
| id         | BIGINT PK    | auto-increment                      |
| name       | VARCHAR(60)  | not null                            |
| email      | VARCHAR(255) | unique, not null                   |
| address    | VARCHAR(400) | not null                            |
| owner_id   | BIGINT FK    | references users.id (STORE_OWNER), nullable, unique |
| created_at | TIMESTAMP    |                                      |
| updated_at | TIMESTAMP    |                                      |

### `ratings`
| Column     | Type      | Notes                                       |
|------------|-----------|---------------------------------------------|
| id         | BIGINT PK | auto-increment                              |
| user_id    | BIGINT FK | references users.id                         |
| store_id   | BIGINT FK | references stores.id                        |
| value      | INT       | 1-5                                          |
| created_at | TIMESTAMP |                                              |
| updated_at | TIMESTAMP |                                              |

Unique constraint on `(user_id, store_id)` — one rating per user per store (updatable).

## Setup

### 1. Database
```sql
CREATE DATABASE store_rating_db;
```

### 2. Backend
```bash
cd backend
# update src/main/resources/application.yml with your DB credentials if needed
mvn spring-boot:run
```
On first run, a default System Administrator is seeded:
- Email: `admin@storerating.com`
- Password: `Admin@1234`

(Change this password after first login, or override via the `app.admin.*`
properties / environment variables before first run.)

### 3. Frontend
```bash
cd frontend
npm install
npm start
```
App runs at `http://localhost:3000`, backend at `http://localhost:8080`.

## API Overview

| Method | Endpoint                              | Role          |
|--------|----------------------------------------|---------------|
| POST   | /api/auth/signup                       | Public        |
| POST   | /api/auth/login                        | Public        |
| PUT    | /api/account/password                  | Any authenticated |
| GET    | /api/account/me                        | Any authenticated |
| GET    | /api/admin/dashboard                   | System Admin  |
| POST   | /api/admin/users                       | System Admin  |
| GET    | /api/admin/users?name=&email=&address=&role=&sortBy=&sortDir= | System Admin |
| GET    | /api/admin/users/{id}                  | System Admin  |
| POST   | /api/admin/stores                      | System Admin  |
| GET    | /api/admin/stores?name=&email=&address=&sortBy=&sortDir= | System Admin |
| GET    | /api/user/stores?name=&address=&sortBy=&sortDir= | Normal User |
| POST   | /api/user/stores/{storeId}/ratings     | Normal User   |
| PUT    | /api/user/stores/{storeId}/ratings     | Normal User   |
| GET    | /api/store-owner/dashboard             | Store Owner   |
