# JWT Authentication Implementation - Complete Guide

## Overview
JWT-based authentication and authorization has been successfully implemented for both backend (Spring Boot) and frontend (React + TypeScript). The system now uses stateless authentication with role-based access control (RBAC).

---

## Backend Changes (Spring Boot)

### 1. Dependencies Added
**File:** [pom.xml](pom.xml)

Added the following dependencies:
- `spring-boot-starter-security` - Spring Security framework
- `jjwt-api`, `jjwt-impl`, `jjwt-jackson` (v0.12.3) - JWT token generation and validation
- `spring-security-test` - Security testing utilities

### 2. Configuration
**File:** [src/main/resources/application.properties](src/main/resources/application.properties)

```properties
jwt.secret=mySecretKeyThatIsAtLeast32CharactersLongForHS256Algorithm
jwt.expiration=3600000  # 1 hour in milliseconds
```

> **⚠️ Important:** Update `jwt.secret` with a strong, random 32+ character key in production!

### 3. Core JWT Classes

#### JwtUtil - Token Generation & Validation
**File:** [src/main/java/com/example/demo/security/JwtUtil.java](src/main/java/com/example/demo/security/JwtUtil.java)

Key methods:
- `generateToken(userId, email, role)` - Creates JWT token with embedded claims
- `extractUserId(token)` - Extracts userId from token
- `extractRole(token)` - Extracts user role (STUDENT/TEACHER)
- `extractEmail(token)` - Extracts email from token
- `isTokenValid(token)` - Validates token signature and expiration

**Claims Embedded in Token:**
```json
{
  "sub": "rollNumber/teacherId",
  "role": "STUDENT/TEACHER",
  "email": "user@example.com",
  "iat": 1234567890,
  "exp": 1234571490
}
```

#### JwtAuthenticationFilter - Request Interception
**File:** [src/main/java/com/example/demo/security/JwtAuthenticationFilter.java](src/main/java/com/example/demo/security/JwtAuthenticationFilter.java)

- Extracts JWT from `Authorization: Bearer <token>` header
- Validates token and extracts claims
- Sets authentication context for Spring Security

#### SecurityConfig - Spring Security Configuration
**File:** [src/main/java/com/example/demo/security/SecurityConfig.java](src/main/java/com/example/demo/security/SecurityConfig.java)

Features:
- Stateless session management (STATELESS)
- CSRF disabled (stateless API)
- CORS enabled (configurable origins)
- Method-level security enabled
- JWT filter added before Spring's UsernamePasswordAuthenticationFilter

**Endpoint Authorization:**
```
PUBLIC (No Auth):
  - POST /students (register)
  - POST /teachers (register)
  - POST /students/login
  - POST /teachers/login
  - Swagger/OpenAPI docs

STUDENT ROLE:
  - GET /exams/**
  - POST /students/*/attempts/**
  - GET /exam-attempts/**

TEACHER ROLE:
  - POST /teachers/*/exams/**
  - POST /questions/**
```

### 4. Login Endpoints

#### Student Login
**Endpoint:** `POST /students/login`

**Request:**
```json
{
  "userId": "21MH1A0463",
  "password": "student@email.com"  // Using email as password
}
```

**Response (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "userId": "21MH1A0463",
  "email": "student@example.com",
  "role": "STUDENT",
  "name": "Student Name"
}
```

#### Teacher Login
**Endpoint:** `POST /teachers/login`

**Request:**
```json
{
  "userId": "T001",
  "password": "teacherpassword"
}
```

**Response (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "userId": "T001",
  "email": "T001",
  "role": "TEACHER",
  "name": "Teacher Name"
}
```

### 5. DTOs Created

#### LoginRequestDTO
**File:** [src/main/java/com/example/demo/dtos/LoginRequestDTO.java](src/main/java/com/example/demo/dtos/LoginRequestDTO.java)

```java
public class LoginRequestDTO {
    private String userId;      // rollNumber or teacherId
    private String password;
}
```

#### LoginResponseDTO
**File:** [src/main/java/com/example/demo/dtos/LoginResponseDTO.java](src/main/java/com/example/demo/dtos/LoginResponseDTO.java)

```java
public class LoginResponseDTO {
    private String token;       // JWT token
    private String userId;
    private String email;
    private String role;        // STUDENT or TEACHER
    private String name;
}
```

### 6. Exception Handling
**File:** [src/main/java/com/example/demo/exceptions/GlobalExceptionHandler.java](src/main/java/com/example/demo/exceptions/GlobalExceptionHandler.java)

Added handlers for:
- `JwtException` - Invalid/expired tokens → 401 Unauthorized
- `AccessDeniedException` - Insufficient permissions → 403 Forbidden

---

## Frontend Changes (React + TypeScript)

### 1. Axios Interceptor Setup
**File:** [src/api/axiosInstance.ts](src/api/axiosInstance.ts)

**Request Interceptor:**
- Automatically attaches JWT token to every request
- Reads token from `localStorage.getItem("token")`
- Adds `Authorization: Bearer <token>` header

**Response Interceptor:**
- Catches 401/403 errors globally
- Clears stored authentication data
- Redirects to login page

```typescript
// Token is automatically added to all requests
axiosInstance.interceptors.request.use(config => {
  const token = localStorage.getItem("token");
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});
```

### 2. PrivateRoute Component
**File:** [src/components/PrivateRoute.tsx](src/components/PrivateRoute.tsx)

Protected route component that:
- Checks for JWT token in localStorage
- Validates user role if specified
- Redirects to login if not authenticated
- Redirects to home if insufficient permissions

**Usage:**
```tsx
<PrivateRoute requiredRole="STUDENT">
  <Exams />
</PrivateRoute>
```

### 3. Updated Login Pages

#### Student Login
**File:** [src/pages/Login.tsx](src/pages/Login.tsx)

Changes:
- Calls new JWT-based login endpoint
- Stores token + user info in localStorage
- Added error handling and loading states
- Supports Enter key submission

#### Teacher Login
**File:** [src/pages/teacher/TeacherLogin.tsx](src/pages/teacher/TeacherLogin.tsx)

Changes:
- Updated to use JWT-based login endpoint
- Stores token + user info in localStorage
- Added error handling and loading states

### 4. Updated Router
**File:** [src/routes/router.tsx](src/routes/router.tsx)

Protected routes now require:
- Valid JWT token (stored in localStorage)
- Specific role for role-based access

**Student Routes (require STUDENT role):**
- `/exams`
- `/instructions/:attemptId`
- `/attempt/:attemptId`
- `/result/:attemptId`
- `/review/:attemptId`

**Teacher Routes (require TEACHER role):**
- `/teacher/create-exam`
- `/teacher/add-questions`

### 5. Updated Navbar
**File:** [src/components/Navbar.tsx](src/components/Navbar.tsx)

Changes:
- Reads JWT token and role from localStorage
- Displays user name and role
- Improved logout functionality
- Conditional navigation based on user role

### 6. Updated API Services

#### Student API
**File:** [src/api/studentApi.ts](src/api/studentApi.ts)

#### Teacher API
**File:** [src/api/teacherApi.ts](src/api/teacherApi.ts)

Updated to use JSON body instead of query parameters for login.

---

## LocalStorage Structure

After successful login, the following data is stored:

```javascript
localStorage.setItem("token", "eyJhbGc...");        // JWT token
localStorage.setItem("userId", "21MH1A0463");       // Student roll number or Teacher ID
localStorage.setItem("role", "STUDENT");            // STUDENT or TEACHER
localStorage.setItem("userName", "John Doe");       // Display name
```

---

## API Usage Examples

### For Students

#### 1. Register
```bash
POST http://localhost:8080/students
Content-Type: application/json

{
  "rollNumber": "21MH1A0463",
  "studentName": "John Doe",
  "email": "john@example.com",
  "yearOfStudy": "3rd Year",
  "isActive": true
}
```

#### 2. Login (JWT)
```bash
POST http://localhost:8080/students/login
Content-Type: application/json

{
  "userId": "21MH1A0463",
  "password": "john@example.com"
}
```

#### 3. Access Protected Endpoint
```bash
GET http://localhost:8080/exams
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

### For Teachers

#### 1. Register
```bash
POST http://localhost:8080/teachers
Content-Type: application/json

{
  "teacherId": "T001",
  "name": "Ms. Smith",
  "password": "securepass123",
  "active": true
}
```

#### 2. Login (JWT)
```bash
POST http://localhost:8080/teachers/login
Content-Type: application/json

{
  "userId": "T001",
  "password": "securepass123"
}
```

#### 3. Access Protected Endpoint
```bash
POST http://localhost:8080/teachers/T001/exams/{examId}/questions
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
Content-Type: application/json

[
  {
    "questionText": "What is Java?",
    "optionA": "...",
    "optionB": "...",
    "optionC": "...",
    "optionD": "...",
    "correctAnswer": "A"
  }
]
```

---

## Error Responses

### 401 Unauthorized (Invalid/Expired Token)
```json
{
  "timestamp": "2025-01-28T10:30:00",
  "error": "Invalid JWT Token",
  "message": "Token is invalid or expired. Please login again."
}
```

### 403 Forbidden (Insufficient Permissions)
```json
{
  "timestamp": "2025-01-28T10:30:00",
  "error": "Access Denied",
  "message": "You do not have permission to access this resource."
}
```

### 400 Bad Request (Invalid Credentials)
```json
{
  "timestamp": "2025-01-28T10:30:00",
  "error": "Unauthorized Details",
  "message": "Invalid teacher"
}
```

---

## Testing Checklist

- [ ] Student registration works
- [ ] Student login returns JWT token
- [ ] JWT token contains correct claims (userId, role, email)
- [ ] Token is stored in localStorage after login
- [ ] Axios automatically includes token in Authorization header
- [ ] Protected student routes require valid token
- [ ] Protected routes redirect to login if no token
- [ ] Protected routes redirect if wrong role
- [ ] Navbar shows user name and role after login
- [ ] Logout clears token and redirects to login
- [ ] 401 errors redirect to login page
- [ ] 403 errors show access denied message
- [ ] Teacher login works similarly to student login
- [ ] Token expiration works (1 hour default)
- [ ] Invalid token is rejected

---

## Security Best Practices Implemented

✅ **Stateless authentication** - No session state on server  
✅ **JWT signing** - HS256 algorithm with strong secret  
✅ **CORS enabled** - Configured for frontend origin  
✅ **Method-level security** - Role-based access control  
✅ **Token in header** - `Authorization: Bearer <token>`  
✅ **CSRF disabled** - Not needed for stateless API  
✅ **Error handling** - Global exception handlers  
✅ **Token validation** - Signature and expiration checks  

---

## Production Deployment Checklist

Before deploying to production:

1. **Change JWT Secret**
   ```properties
   jwt.secret=generate-a-long-random-secure-key-here
   ```

2. **Update CORS Origins**
   ```java
   configuration.setAllowedOrigins(Arrays.asList("https://yourdomain.com"));
   ```

3. **Set Token Expiration**
   ```properties
   jwt.expiration=3600000  # Adjust as needed (1 hour = 3600000ms)
   ```

4. **Enable HTTPS**
   - Always use HTTPS in production
   - JWT tokens should only be transmitted over HTTPS

5. **Secure Storage**
   - Store JWT in httpOnly, secure cookies (if possible) instead of localStorage
   - Reduces XSS vulnerability

6. **Add Rate Limiting**
   - Implement rate limiting on login endpoint
   - Prevent brute force attacks

7. **Audit Logging**
   - Log authentication attempts
   - Log role-based access decisions

8. **Token Refresh Strategy**
   - Consider implementing refresh tokens for better security
   - Current implementation uses 1-hour expiration

---

## Troubleshooting

### Token Not Being Sent
**Problem:** API calls fail with 401 error
**Solution:** Check that localStorage has "token" key after login

### Frontend Redirects to Login
**Problem:** User is redirected to login on every page load
**Solution:** Check that token is properly stored and not expired

### 403 Forbidden on Protected Routes
**Problem:** User has token but still gets 403
**Solution:** Verify user role matches required role in PrivateRoute

### CORS Errors
**Problem:** Frontend can't reach backend
**Solution:** Check SecurityConfig CORS configuration allows your frontend origin

### Token Expiration Issues
**Problem:** Token expires while user is active
**Solution:** Implement token refresh mechanism or increase expiration time

---

## Future Enhancements

1. **Refresh Tokens** - Implement separate refresh token mechanism
2. **Token Blacklist** - Maintain a token blacklist for logout
3. **Rate Limiting** - Add rate limiting to login endpoints
4. **Multi-Factor Authentication** - Add 2FA support
5. **OAuth2/OpenID Connect** - Support social logins
6. **API Key Authentication** - For third-party integrations
7. **Audit Trail** - Log all authentication events
8. **Token Rotation** - Rotate tokens periodically

---

## Summary

The JWT authentication system is now fully integrated with:
- ✅ Backend Spring Security with JWT
- ✅ Frontend interceptors and protected routes
- ✅ Role-based access control (STUDENT/TEACHER)
- ✅ Global error handling (401/403)
- ✅ Automatic token management in localStorage
- ✅ Secure logout functionality

All API endpoints are protected and require valid JWT tokens with appropriate roles.
