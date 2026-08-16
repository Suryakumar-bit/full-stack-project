# Smart Campus Complaint & Service Management System

A full-stack web application for managing complaints and campus services at an educational institution.

- **Frontend:** React 18 + Vite 5 + Chart.js (dark sidebar dashboard, role-based areas)
- **Backend:** Spring Boot 3.5.3 (Java 21), Spring Security + JWT, Spring Data JPA, MySQL 8
- **Roles:** Student, Staff, Admin

## Features

- JWT-based authentication and role-based authorization (student / staff / admin)
- Complaint lifecycle `SUBMITTED → ASSIGNED → IN_PROGRESS → RESOLVED → CLOSED`
  - staff may only advance one step at a time; admin may assign and jump statuses; no backwards moves
- Complaint images (JPG/PNG/WEBP), comments, full status audit history
- In-app notifications for status changes and assignments (student & staff bell)
- One-time star-rating feedback when a complaint is resolved
- Admin management: students (enable/disable), staff CRUD, departments, categories
- Admin analytics dashboard (by category / status / department / priority / month, resolution rate, average rating)
- Bootstrap admin auto-created on first startup (or load `database/database.sql`)

## Tech stack & requirements

| Tool       | Version              |
|------------|----------------------|
| Java       | 21 (JDK 21+)         |
| Maven      | 3.8+                 |
| Node.js    | 18+ / 20+            |
| MySQL      | 8.x                  |

## Project structure

```
smart-campus-complaints/
├── backend/                      # Spring Boot REST API
│   ├── pom.xml
│   ├── .env.example              # environment variable template
│   └── src/
│       ├── main/java/com/campus/complaint/
│       │   ├── controller/       # REST endpoints
│       │   ├── service/          # business logic
│       │   ├── repository/       # Spring Data repositories
│       │   ├── entity/           # JPA entities
│       │   ├── dto/              # request/response records
│       │   ├── security/         # JWT, filters, user details
│       │   ├── config/           # security, web, data initializer
│       │   └── exception/        # global error handling
│       └── test/                 # integration tests (H2)
├── frontend/                     # React + Vite SPA
│   └── src/
│       ├── pages/                # login, dashboards, admin CRUD, analytics
│       ├── components/           # layout, badges, complaint view, pagination
│       ├── context/              # auth context
│       └── api/                  # fetch client with JWT handling
├── database/database.sql         # optional MySQL schema + demo data
└── README.md
```

## Backend setup

### 1. Prepare MySQL

Create the database (the app can create it automatically when the URL includes
`createDatabaseIfNotExist=true`):

```sql
CREATE DATABASE IF NOT EXISTS campus_complaints;
```

Optionally load the full schema + demo data:

```bash
mysql -u root -p < database/database.sql
```

### 2. Configure environment

Copy the template and fill in your MySQL credentials:

```bash
cd backend
cp .env.example .env        # Windows: copy .env.example .env
```

Set at least:

```dotenv
DB_URL=jdbc:mysql://localhost:3306/campus_complaints?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
DB_USERNAME=root
DB_PASSWORD=your_db_password_here
JWT_SECRET=some_long_random_secret
```

Environment variables are picked up automatically by Spring Boot (`SPRING_APPLICATION_JSON`
alternative or IDE run config also work). If you run from the IDE, add these to the run
configuration instead.

> Note: `application.properties` defaults to `root/root` for local convenience — change it
> via env vars, never leave real credentials in code.

### 3. Run the backend

```bash
cd backend
mvn spring-boot:run
```

The API starts on **http://localhost:8080**. On first startup the bootstrap admin and the
default departments/categories are seeded automatically.

### 4. Run the tests

```bash
cd backend
mvn test
```

Tests run against an in-memory H2 database (see `src/test/resources/application-test.properties`).

## Frontend setup

```bash
cd frontend
npm install
npm run dev
```

The app runs on **http://localhost:5173** and proxies `/api` and `/uploads` to the backend.

## Demo accounts

| Role    | Email             | Password   |
|---------|-------------------|------------|
| Admin   | `admin@campus.edu`| `Admin@123`|
| Staff   | `staff1@campus.edu` | `Staff@123` (only exists if you load `database.sql`) |
| Student | `student1@campus.edu` | `Student@123` (only exists if you load `database.sql`) |

Students can also self-register from the login page. Admin can create staff accounts in the UI.

## API overview

| Method | Endpoint                          | Role      | Purpose                         |
|--------|-----------------------------------|-----------|---------------------------------|
| POST   | `/api/auth/register`              | public    | student self-registration       |
| POST   | `/api/auth/login`                 | public    | obtain JWT                      |
| GET    | `/api/complaints/categories`      | any auth  | list complaint categories       |
| POST   | `/api/complaints`                 | STUDENT   | create complaint (multipart)    |
| GET    | `/api/complaints/my`              | STUDENT   | list own complaints             |
| GET    | `/api/complaints/{id}`            | owner/staff/admin | complaint detail      |
| POST   | `/api/complaints/{id}/comments`   | owner/staff/admin | add comment           |
| POST   | `/api/complaints/{id}/feedback`   | STUDENT   | rate a resolved complaint       |
| GET    | `/api/student/dashboard`          | STUDENT   | dashboard stats                 |
| GET    | `/api/student/profile`            | STUDENT   | profile                         |
| GET/PUT| `/api/student/notifications*`     | STUDENT   | notifications                   |
| GET    | `/api/staff/dashboard`            | STAFF     | dashboard stats                 |
| GET    | `/api/staff/complaints`           | STAFF     | assigned complaints (filtered)  |
| PUT    | `/api/staff/complaints/{id}/status`| STAFF    | advance status one step         |
| GET    | `/api/staff/profile`              | STAFF     | profile                         |
| GET/PUT| `/api/staff/notifications*`       | STAFF     | notifications                   |
| GET    | `/api/admin/dashboard`            | ADMIN     | dashboard stats                 |
| GET    | `/api/admin/complaints`           | ADMIN     | search + filter complaints      |
| GET    | `/api/admin/complaints/{id}`      | ADMIN     | complaint detail                |
| PUT    | `/api/admin/complaints/{id}/assign`| ADMIN    | assign staff/department         |
| PUT    | `/api/admin/complaints/{id}/status`| ADMIN    | set any next status             |
| GET    | `/api/admin/students`             | ADMIN     | list students                   |
| PUT    | `/api/admin/students/{userId}/toggle-active` | ADMIN | enable/disable student |
| GET/POST/PUT/DELETE | `/api/admin/staff*`       | ADMIN     | staff CRUD                      |
| GET/POST/PUT/DELETE | `/api/admin/departments*` | ADMIN     | department CRUD                 |
| GET/POST/PUT/DELETE | `/api/admin/categories*`  | ADMIN     | category CRUD                   |
| GET    | `/api/admin/analytics`            | ADMIN     | chart data                      |

A ready-to-import **Postman collection** is included at `postman/SmartCampusComplaints.postman_collection.json`.

## License

Project work — provided for academic/demonstration purposes.
