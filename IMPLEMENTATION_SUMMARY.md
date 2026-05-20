# JWT Authentication Implementation - Change Summary

## 📋 Overview
A complete JWT-based authentication system has been integrated into your full-stack application, replacing the previous session-based authentication. All changes are minimal, focused, and follow best practices.

---

## 🔐 Backend Changes (Spring Boot)

### New Files Created

#### 1. **JwtUtil.java** (Security Utility)
📁 `src/main/java/com/example/demo/security/JwtUtil.java`

- Token generation with embedded claims
- Token validation and expiration checking
- Claim extraction (userId, role, email)
- Uses HS256 signing algorithm

#### 2. **JwtAuthenticationFilter.java** (Request Interceptor)
📁 `src/main/java/com/example/demo/security/JwtAuthenticationFilter.java`

- Intercepts every HTTP request
- Extracts JWT from `Authorization: Bearer <token>` header
- Validates token and sets Spring Security context
- Runs once per request (OncePerRequestFilter)

#### 3. **SecurityConfig.java** (Spring Security Configuration)
📁 `src/main/java/com/example/demo/security/SecurityConfig.java`

- Configures stateless session management
- Defines endpoint authorization rules
- Registers JWT filter
- Enables CORS and method-level security
- Configures exception handling

#### 4. **LoginRequestDTO.java** (Data Transfer Object)
📁 `src/main/java/com/example/demo/dtos/LoginRequestDTO.java`

```java
userId: String      // rollNumber (student) or teacherId (teacher)
password: String    // password or email (for students)
```

#### 5. **LoginResponseDTO.java** (Data Transfer Object)
📁 `src/main/java/com/example/demo/dtos/LoginResponseDTO.java`

```java
token: String       // JWT token
userId: String      // rollNumber or teacherId
email: String       // user email
role: String        // STUDENT or TEACHER
name: String        // display name
```

### Modified Files

#### **pom.xml**
- ✅ Added `spring-boot-starter-security`
- ✅ Added `jjwt-api`, `jjwt-impl`, `jjwt-jackson` (v0.12.3)
- ✅ Added `spring-security-test`

#### **application.properties**
```properties
jwt.secret=mySecretKeyThatIsAtLeast32CharactersLongForHS256Algorithm
jwt.expiration=3600000  # 1 hour
```

#### **StudentService.java**
Added `login()` method:
```java
public Student login(String rollNumber, String email)
```
- Validates roll number exists and is active
- Validates email matches
- Returns Student object

#### **StudentController.java**
- ✅ Injected `JwtUtil` dependency
- ✅ Added POST `/students/login` endpoint
- ✅ Returns JWT token + user info in LoginResponseDTO
- ✅ Updated request body from query params to JSON

#### **TeacherController.java**
- ✅ Injected `JwtUtil` dependency
- ✅ Updated POST `/teachers/login` endpoint
- ✅ Changed from query params to JSON request body
- ✅ Returns JWT token + user info in LoginResponseDTO

#### **GlobalExceptionHandler.java**
Added exception handlers:
- `JwtException` → 401 Unauthorized
- `AccessDeniedException` → 403 Forbidden

---

## 🎨 Frontend Changes (React + TypeScript)

### New Files Created

#### 1. **PrivateRoute.tsx** (Protected Route Component)
📁 `src/components/PrivateRoute.tsx`

```tsx
interface PrivateRouteProps {
  children: ReactNode
  requiredRole?: string  // Optional: "STUDENT" or "TEACHER"
}
```

- Checks for JWT token in localStorage
- Validates user role if specified
- Redirects to login if not authenticated
- Redirects to home if insufficient permissions

### Modified Files

#### **Login.tsx** (Student Login Page)
Changes:
- ✅ Calls POST `/students/login` with JWT
- ✅ Stores token, userId, role, userName in localStorage
- ✅ Added error handling and loading states
- ✅ Removed getAllStudents() API call
- ✅ Removed sessionStorage usage

#### **TeacherLogin.tsx** (Teacher Login Page)
Changes:
- ✅ Calls POST `/teachers/login` with JWT
- ✅ Stores token, userId, role, userName in localStorage
- ✅ Added error handling and loading states
- ✅ Changed from storing teacher object to storing token

#### **axiosInstance.ts** (HTTP Client Configuration)
Changes:
- ✅ Request interceptor: Automatically adds JWT to Authorization header
- ✅ Response interceptor: Catches 401/403 and redirects to login
- ✅ Clears localStorage and redirects on auth errors

#### **router.tsx** (Route Configuration)
Changes:
- ✅ Wrapped student routes with `<PrivateRoute requiredRole="STUDENT">`
- ✅ Wrapped teacher routes with `<PrivateRoute requiredRole="TEACHER">`
- ✅ Public routes: login, register, home
- ✅ Protected routes require valid token + correct role

#### **Navbar.tsx** (Navigation Bar)
Changes:
- ✅ Reads token and role from localStorage instead of sessionStorage
- ✅ Displays user name and role when logged in
- ✅ Conditional navigation based on user role
- ✅ Updated logout to clear localStorage

#### **teacherApi.ts** (API Service)
Changes:
- ✅ Updated `teacherLogin()` to use JSON body instead of query params
- ✅ Sends `userId` and `password` in request body

---

## 📊 Data Flow

### Login Flow (Student)
```
1. User enters roll number & email
2. Frontend: POST /students/login
   └─ Request: { userId, password }
3. Backend: Validate credentials
   └─ Extract student email (password field)
   └─ Generate JWT token
4. Backend Response:
   {
     "token": "eyJhbGciOiJIUzI1NiIs...",
     "userId": "21MH1A0463",
     "email": "student@example.com",
     "role": "STUDENT",
     "name": "Student Name"
   }
5. Frontend: Store in localStorage
   - localStorage.setItem("token", token)
   - localStorage.setItem("userId", userId)
   - localStorage.setItem("role", "STUDENT")
   - localStorage.setItem("userName", name)
6. Navigate to /exams
```

### Protected Route Access
```
1. User navigates to /exams
2. PrivateRoute component checks:
   - Is token in localStorage? ✓
   - Is role === "STUDENT"? ✓
3. Route is rendered
4. API calls to /exams automatically include JWT:
   GET /exams
   Authorization: Bearer <token>
```

### Token Validation (Each Request)
```
1. Axios Request Interceptor:
   - Reads token from localStorage
   - Adds Authorization header
   
2. Backend JwtAuthenticationFilter:
   - Extracts token from header
   - Validates signature
   - Checks expiration
   - Extracts userId and role
   - Sets Spring Security context
   
3. Spring Security @PreAuthorize:
   - Checks if user role matches endpoint requirement
   - Allows or denies access
   
4. Response:
   - 200 OK: Access granted
   - 401: Invalid/expired token → redirect to login
   - 403: Wrong role → access denied
```

---

## 🔑 Key Implementation Details

### JWT Token Structure
```
Header:
{
  "alg": "HS256",
  "typ": "JWT"
}

Payload:
{
  "sub": "21MH1A0463",        // Subject (userId)
  "role": "STUDENT",
  "email": "student@example.com",
  "iat": 1706429400,          // Issued at
  "exp": 1706433000           // Expiration (1 hour later)
}

Signature:
HMACSHA256(
  base64UrlEncode(header) + "." +
  base64UrlEncode(payload),
  secret_key
)
```

### Endpoint Authorization Rules
```
PUBLIC (No Auth Required):
✓ POST /students          (register)
✓ POST /students/login    (JWT login)
✓ POST /teachers          (register)
✓ POST /teachers/login    (JWT login)
✓ GET  /swagger-ui/**     (API docs)

STUDENT ONLY (require ROLE_STUDENT):
✓ GET  /exams/**
✓ POST /students/*/attempts/**
✓ GET  /exam-attempts/**

TEACHER ONLY (require ROLE_TEACHER):
✓ POST /teachers/*/exams/**
✓ POST /questions/**

AUTHENTICATED (any valid token):
✓ Other endpoints
```

### localStorage Structure
```javascript
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "userId": "21MH1A0463",
  "role": "STUDENT",
  "userName": "John Doe"
}
```

---

## ✅ Features Implemented

### Backend Security
- ✅ JWT token generation with HS256 signing
- ✅ Token validation on every request
- ✅ Automatic token expiration (1 hour)
- ✅ Role-based access control (STUDENT/TEACHER)
- ✅ Stateless authentication (no sessions)
- ✅ Spring Security integration
- ✅ Global exception handling (401/403)
- ✅ CORS configuration

### Frontend Security
- ✅ Automatic JWT attachment to all requests
- ✅ Protected routes with role validation
- ✅ Global error handling (401/403)
- ✅ Automatic redirect to login on auth failure
- ✅ User info display in navbar
- ✅ Secure logout (clear localStorage)
- ✅ localStorage persistence across page refreshes

---

## 🧪 Testing Checklist

### Backend Testing
- [ ] Student registration works
- [ ] Student login returns valid JWT
- [ ] JWT has correct claims (sub, role, email)
- [ ] Token expires after 1 hour
- [ ] Invalid token is rejected (401)
- [ ] Wrong role gets 403 error
- [ ] Teacher login works similarly
- [ ] CORS headers are present

### Frontend Testing
- [ ] Login page calls correct endpoint
- [ ] Token is stored in localStorage
- [ ] PrivateRoute checks for token
- [ ] PrivateRoute checks user role
- [ ] Navigation redirects without token
- [ ] Navbar shows user info when logged in
- [ ] Logout clears token and navigates to login
- [ ] API interceptor adds Authorization header
- [ ] 401 response triggers logout and redirect
- [ ] Protected routes work with correct role
- [ ] Protected routes block wrong role

---

## ⚠️ Important Notes

### For Production
1. **Change JWT Secret** - Generate a strong random key:
   ```bash
   openssl rand -base64 32
   ```

2. **Use HTTPS Only** - JWT tokens should only be transmitted over HTTPS

3. **Update CORS Origins** - Set allowed frontend domains:
   ```java
   configuration.setAllowedOrigins(Arrays.asList("https://yourdomain.com"));
   ```

4. **Increase Token Expiration** - 1 hour may be too short for production
   ```properties
   jwt.expiration=86400000  # 24 hours
   ```

5. **Implement Refresh Tokens** - Consider adding refresh token mechanism

### Student Login Behavior
- Uses **email** as the "password" field
- This is validated against the stored email in Student entity
- For production, implement proper password hashing with BCrypt

### Teacher Login Behavior
- Uses actual **password** field
- For production, implement BCrypt password hashing

---

## 📁 File Summary

### Backend Files Created: 5
1. `security/JwtUtil.java`
2. `security/JwtAuthenticationFilter.java`
3. `security/SecurityConfig.java`
4. `dtos/LoginRequestDTO.java`
5. `dtos/LoginResponseDTO.java`

### Backend Files Modified: 6
1. `pom.xml`
2. `application.properties`
3. `services/StudentService.java`
4. `controllers/StudentController.java`
5. `controllers/TeacherController.java`
6. `exceptions/GlobalExceptionHandler.java`

### Frontend Files Created: 1
1. `components/PrivateRoute.tsx`

### Frontend Files Modified: 6
1. `pages/Login.tsx`
2. `pages/teacher/TeacherLogin.tsx`
3. `api/axiosInstance.ts`
4. `api/teacherApi.ts`
5. `routes/router.tsx`
6. `components/Navbar.tsx`

**Total: 11 files created, 12 files modified**

---

## 🚀 Next Steps

1. **Test the Implementation**
   - Start both backend and frontend servers
   - Register a student
   - Login and verify token is stored
   - Access protected routes
   - Test role-based access control

2. **Secure Production Deployment**
   - Change JWT secret
   - Enable HTTPS
   - Update CORS origins
   - Implement password hashing

3. **Optional Enhancements**
   - Implement refresh tokens
   - Add rate limiting on login
   - Add audit logging
   - Implement token blacklist for logout
   - Add 2-factor authentication

---

## 📞 Support

All changes include comprehensive comments explaining:
- What each component does
- How it fits into the authentication flow
- Parameter and return value descriptions
- Usage examples

For detailed information, refer to:
- [JWT_IMPLEMENTATION_GUIDE.md](JWT_IMPLEMENTATION_GUIDE.md) - Complete guide
- [JWT_QUICK_REFERENCE.md](JWT_QUICK_REFERENCE.md) - Quick reference
