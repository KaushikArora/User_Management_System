# Xebia User Management System

A full-stack User Management System built for the Xebia Virtual Internship featuring JWT authentication, role-based access control, and Cloudinary image storage.

## Tech Stack

### Backend
- **Java 17** + **Spring Boot 3.2.5**
- **Spring Security** + **JWT** (io.jsonwebtoken:jjwt 0.12.5)
- **Spring Data JPA** + **Hibernate**
- **PostgreSQL** (prod) / **H2** (dev)
- **Cloudinary** Java SDK
- **Lombok** + **MapStruct**
- **Bean Validation** (jakarta.validation)
- **Maven**

### Frontend
- **React 18** + **TypeScript**
- **TailwindCSS v4**
- **React Hook Form** + **Zod v4**
- **Axios** + **React Query** (TanStack Query)
- **React Router v6**
- **Lucide React** (icons)

## Project Structure

```
User_Management_system/
├── backend/
│   ├── pom.xml
│   └── src/main/java/com/xebia/ums/
│       ├── XebiaUmsApplication.java
│       ├── config/
│       │   ├── SecurityConfig.java
│       │   ├── CorsConfig.java
│       │   └── DataInitializer.java
│       ├── controller/
│       │   ├── AuthController.java
│       │   └── UserController.java
│       ├── dto/
│       │   ├── ApiErrorDTO.java
│       │   ├── LoginRequestDTO.java
│       │   ├── LoginResponseDTO.java
│       │   ├── UserDTO.java
│       │   ├── UserRegistrationDTO.java
│       │   └── UserUpdateDTO.java
│       ├── entity/
│       │   ├── User.java
│       │   ├── UserRole.java
│       │   └── UserStatus.java
│       ├── exception/
│       │   ├── DuplicateEmailException.java
│       │   ├── FileStorageException.java
│       │   ├── GlobalExceptionHandler.java
│       │   ├── PasswordMismatchException.java
│       │   ├── SelfActionException.java
│       │   └── UserNotFoundException.java
│       ├── mapper/
│       │   └── UserMapper.java
│       ├── repository/
│       │   └── UserRepository.java
│       ├── security/
│       │   ├── CustomUserDetailsService.java
│       │   ├── JwtAuthenticationEntryPoint.java
│       │   ├── JwtAuthenticationFilter.java
│       │   ├── JwtTokenProvider.java
│       │   └── UserPrincipal.java
│       └── service/
│           ├── FileStorageService.java
│           ├── UserService.java
│           └── impl/
│               ├── CloudinaryFileStorageService.java
│               └── UserServiceImpl.java
├── frontend/
│   ├── index.html
│   ├── package.json
│   ├── vite.config.ts
│   └── src/
│       ├── main.tsx
│       ├── App.tsx
│       ├── index.css
│       ├── components/
│       │   ├── ConfirmModal.tsx
│       │   ├── EditUserModal.tsx
│       │   └── ProtectedRoute.tsx
│       ├── context/
│       │   └── AuthContext.tsx
│       ├── lib/
│       │   ├── api.ts
│       │   └── validations.ts
│       ├── pages/
│       │   ├── AdminDashboard.tsx
│       │   ├── LoginPage.tsx
│       │   ├── ProfilePage.tsx
│       │   └── RegisterPage.tsx
│       └── types/
│           └── index.ts
└── .env.example
```

## Quick Start

### Backend

```bash
cd backend
# Dev mode (H2 in-memory database)
mvn spring-boot:run

# Prod mode (PostgreSQL)
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

### Frontend

```bash
cd frontend
npm install
npm run dev
```

Frontend runs at `http://localhost:5173`, Backend at `http://localhost:8080`.

## Default Credentials (Dev Mode)

| Role  | Email            | Password   |
|-------|------------------|------------|
| Admin | admin@xebia.com  | Admin@123  |
| User  | rahul@xebia.com  | User@1234  |
| User  | priya@xebia.com  | User@1234  |

## API Endpoints

| Method | Endpoint                          | Auth       | Description              |
|--------|-----------------------------------|------------|--------------------------|
| POST   | /api/v1/auth/login                | Public     | Login → returns JWT      |
| POST   | /api/v1/users/register            | Public     | Register new user        |
| GET    | /api/v1/users                     | ADMIN      | Get all users (paginated)|
| GET    | /api/v1/users/stats               | ADMIN      | Dashboard statistics     |
| GET    | /api/v1/users/{id}                | Auth       | Get user by ID           |
| PUT    | /api/v1/users/{id}                | Auth+Own   | Update user              |
| PATCH  | /api/v1/users/{id}/toggle-status  | ADMIN      | Enable/Disable user      |
| DELETE | /api/v1/users/{id}                | ADMIN      | Delete user              |

## Environment Variables

See `.env.example` for all required configuration.

## Author

**Gs Dwiwedi** — Xebia Virtual Internship
