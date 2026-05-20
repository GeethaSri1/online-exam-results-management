# JWT Authentication Architecture Diagram

## System Architecture

```
┌─────────────────────────────────────────────────────────────────────┐
│                         FRONTEND (React)                             │
├─────────────────────────────────────────────────────────────────────┤
│                                                                      │
│  ┌──────────────┐  ┌────────────────────┐  ┌───────────────────┐  │
│  │  Login Page  │  │  Protected Routes  │  │   Navbar.tsx      │  │
│  │ (JWT storage)│  │  (Role Validation) │  │  (User Info)      │  │
│  └──────────────┘  └────────────────────┘  └───────────────────┘  │
│         │                    │                      │               │
│         │    ┌───────────────┴──────────────────┐  │               │
│         │    │   Axios Interceptor             │  │               │
│         │    │   - Add Authorization Header    │  │               │
│         │    │   - Handle 401/403 errors       │  │               │
│         │    │   - Redirect to login           │  │               │
│         │    └────────────────┬────────────────┘  │               │
│         └────────────────────┬─────────────────────┘               │
│                              │                                     │
│                    HTTP Request with JWT                           │
│                              │                                     │
└──────────────────────────────┼─────────────────────────────────────┘
                               │
                               │  Bearer Token in Authorization Header
                               │
┌──────────────────────────────┼─────────────────────────────────────┐
│                              ▼                                      │
│                    BACKEND (Spring Boot)                            │
├─────────────────────────────────────────────────────────────────────┤
│                                                                      │
│  ┌────────────────────────────────────────────────────────────┐   │
│  │  JwtAuthenticationFilter                                   │   │
│  │  - Extract token from Authorization header                │   │
│  │  - Validate token signature                               │   │
│  │  - Check token expiration                                 │   │
│  │  - Set Spring Security context                            │   │
│  └──────────────────────┬─────────────────────────────────────┘   │
│                         │                                           │
│        ┌────────────────┴─────────────────┐                        │
│        │ Token Valid?                      │ Token Invalid/Expired  │
│        ▼                                   ▼                        │
│  ┌──────────────────┐              ┌──────────────┐               │
│  │ Set Auth Context │              │ Return 401   │               │
│  │ with Role        │              │ Unauthorized │               │
│  └────────┬─────────┘              └──────────────┘               │
│           │                                                         │
│           ▼                                                         │
│  ┌────────────────────────────────────────────────────────────┐   │
│  │  Spring Security Authorization                             │   │
│  │  - Check @PreAuthorize annotation                          │   │
│  │  - Verify user role matches requirement                   │   │
│  │  - Allow or deny access                                    │   │
│  └──────────┬───────────────────────────┬──────────────────────┘   │
│             │                           │                           │
│   Access Granted                   Access Denied (403)              │
│             │                           │                           │
│             ▼                           ▼                           │
│  ┌──────────────────────┐    ┌────────────────────┐                │
│  │ Execute Controller   │    │ Return 403         │                │
│  │ Return Response (200)│    │ Forbidden          │                │
│  └──────────────────────┘    └────────────────────┘                │
│                                                                      │
└──────────────────────────────────────────────────────────────────────┘
```

---

## JWT Token Flow

```
┌─────────────────────────────────────────────────────────────────┐
│ 1. USER SUBMITS CREDENTIALS                                     │
├─────────────────────────────────────────────────────────────────┤
│                                                                  │
│  Roll Number: 21MH1A0463                                        │
│  Email:       student@example.com                              │
│                                                                  │
└──────────────────────┬──────────────────────────────────────────┘
                       │
                       │ POST /students/login
                       │ {
                       │   "userId": "21MH1A0463",
                       │   "password": "student@example.com"
                       │ }
                       ▼
┌──────────────────────────────────────────────────────────────────┐
│ 2. BACKEND AUTHENTICATES USER                                   │
├──────────────────────────────────────────────────────────────────┤
│                                                                  │
│  ✓ Find student by roll number                                  │
│  ✓ Validate email matches                                       │
│  ✓ Check student is active                                      │
│                                                                  │
└──────────────────────┬──────────────────────────────────────────┘
                       │
                       │ Authentication Success
                       ▼
┌──────────────────────────────────────────────────────────────────┐
│ 3. GENERATE JWT TOKEN                                            │
├──────────────────────────────────────────────────────────────────┤
│                                                                  │
│  Header: {                                                       │
│    "alg": "HS256",                                              │
│    "typ": "JWT"                                                 │
│  }                                                               │
│                                                                  │
│  Payload: {                                                      │
│    "sub": "21MH1A0463",                                         │
│    "role": "STUDENT",                                           │
│    "email": "student@example.com",                              │
│    "iat": 1706429400,                                           │
│    "exp": 1706433000                          ← 1 hour later    │
│  }                                                               │
│                                                                  │
│  Signature: HMACSHA256(header.payload, secret_key)              │
│                                                                  │
└──────────────────────┬──────────────────────────────────────────┘
                       │
                       │ Return JWT Token
                       ▼
┌──────────────────────────────────────────────────────────────────┐
│ 4. FRONTEND STORES TOKEN                                         │
├──────────────────────────────────────────────────────────────────┤
│                                                                  │
│  localStorage.setItem("token", token)                           │
│  localStorage.setItem("userId", "21MH1A0463")                   │
│  localStorage.setItem("role", "STUDENT")                        │
│  localStorage.setItem("userName", "John Doe")                   │
│                                                                  │
└──────────────────────┬──────────────────────────────────────────┘
                       │
                       │ Navigate to /exams
                       ▼
┌──────────────────────────────────────────────────────────────────┐
│ 5. SUBSEQUENT API REQUESTS                                       │
├──────────────────────────────────────────────────────────────────┤
│                                                                  │
│  GET /exams                                                      │
│  Authorization: Bearer eyJhbGciOiJIUzI1NiIs...                 │
│                                                                  │
│  ✓ Axios interceptor adds Authorization header                  │
│  ✓ Backend validates token signature                            │
│  ✓ Backend checks expiration                                    │
│  ✓ Backend extracts userId and role                             │
│  ✓ Spring Security checks role authorization                    │
│  ✓ Return requested data (200 OK)                               │
│                                                                  │
└──────────────────────┬──────────────────────────────────────────┘
                       │
                       │ User can access protected resources
                       ▼
                    ✅ SUCCESS
```

---

## Authentication States

```
┌─────────────────────┐
│  NOT AUTHENTICATED  │
│  ✗ No token        │
│  ✗ No role         │
└──────────┬──────────┘
           │
           │ Click "Login" & Submit Credentials
           │
           ▼
┌─────────────────────────────────┐
│  AUTHENTICATING                 │
│  ⏳ Loading...                   │
│  (API request in progress)      │
└──────────┬──────────────────────┘
           │
      ┌────┴────┐
      │          │
Success│          │ Failure
      │          │
      ▼          ▼
┌──────────────┐ ┌──────────────┐
│ AUTHENTICATED│ │ ERROR        │
│ ✓ Token      │ │ ✗ Invalid    │
│ ✓ Role       │ │   Credentials│
│ ✓ User Info  │ │ ✗ Show Error │
└──────────────┘ └──────────────┘
      │                 │
      │                 │ User re-enters credentials
      │                 │
      │                 └──────┐
      │                        │
      │ Token Expires          │
      │ (1 hour)               │
      │ │                      │
      ▼ ▼                      ▼
┌──────────────────────────────────┐
│  REDIRECT TO LOGIN               │
│  ✓ Clear token & role            │
│  ✓ Redirect to /login            │
│  ✓ Show "Session Expired"        │
└──────────────────────────────────┘
```

---

## Role-Based Access Control

```
┌─────────────────────────────────┐
│  USER REQUESTS PROTECTED ROUTE  │
├─────────────────────────────────┤
│  GET /exams                     │
│  Role required: STUDENT         │
└──────────┬──────────────────────┘
           │
           │ PrivateRoute checks:
           │
           ├─ Is token in localStorage? 
           │  
           ├─ Is role === "STUDENT"?
           │
           ▼
     ┌─────────────┐
     │ BOTH TRUE?  │
     └──┬──────┬───┘
        │      │
       YES    NO
        │      │
        │      ▼
        │   ┌───────────────────┐
        │   │ REDIRECT TO LOGIN │
        │   │ or HOME           │
        │   └───────────────────┘
        │
        ▼
    ┌──────────────────────┐
    │ RENDER COMPONENT     │
    │ Allow access to /exams
    │ Make API calls       │
    │ Display data         │
    └──────────────────────┘
```

---

## Error Handling Flow

```
┌─────────────────────────────┐
│  API REQUEST WITH TOKEN     │
│  GET /exams                 │
│  Auth: Bearer <token>       │
└──────────────┬──────────────┘
               │
               ▼
    ┌──────────────────────┐
    │ VALIDATE TOKEN       │
    └──────┬───────┬───────┘
           │       │
        Valid   Invalid/Expired
           │       │
           │       ▼
           │   ┌────────────────┐
           │   │ Return 401     │
           │   │ Unauthorized   │
           │   └────┬───────────┘
           │        │
           │        │ Frontend receives 401
           │        │
           │        ▼
           │   ┌──────────────────────┐
           │   │ Clear localStorage   │
           │   │ Redirect to /login   │
           │   │ Show error message   │
           │   └──────────────────────┘
           │
           ▼
    ┌──────────────────────┐
    │ CHECK AUTHORIZATION  │
    │ @PreAuthorize        │
    └──────┬───────┬───────┘
           │       │
        ALLOW    DENY
           │       │
           │       ▼
           │   ┌────────────────┐
           │   │ Return 403     │
           │   │ Forbidden      │
           │   └────┬───────────┘
           │        │
           │        │ Frontend receives 403
           │        │
           │        ▼
           │   ┌──────────────────────┐
           │   │ Show error message   │
           │   │ Redirect to home     │
           │   │ Display 403 page     │
           │   └──────────────────────┘
           │
           ▼
    ┌──────────────────────┐
    │ PROCESS REQUEST      │
    │ Execute controller   │
    │ Query database       │
    │ Return data (200)    │
    └──────────────────────┘
```

---

## Request Lifecycle

```
User Interaction
       │
       ▼
┌──────────────────────────────────┐
│ 1. User clicks "Login"           │
│    Enters credentials            │
│    Clicks "Login" button         │
└────────────┬─────────────────────┘
             │
             ▼
┌──────────────────────────────────┐
│ 2. Frontend (Login.tsx)          │
│    Captures roll number & email  │
│    Makes HTTP POST request       │
│    Shows loading state           │
└────────────┬─────────────────────┘
             │
             ├─ /students/login
             │ {
             │   "userId": "...",
             │   "password": "..."
             │ }
             │
             ▼
┌──────────────────────────────────┐
│ 3. Axios Interceptor             │
│    (Request)                     │
│    Adds Content-Type header      │
│    (Not JWT yet)                 │
└────────────┬─────────────────────┘
             │
             ▼
┌──────────────────────────────────┐
│ 4. Backend Controller            │
│    StudentController.login()     │
│    Receives request body         │
│    Extracts userId & password    │
└────────────┬─────────────────────┘
             │
             ▼
┌──────────────────────────────────┐
│ 5. Backend Service               │
│    StudentService.login()        │
│    Validates credentials         │
│    Returns Student object        │
└────────────┬─────────────────────┘
             │
             ▼
┌──────────────────────────────────┐
│ 6. JWT Generation                │
│    JwtUtil.generateToken()       │
│    Creates JWT with claims       │
│    Signs with HS256              │
│    Returns token string          │
└────────────┬─────────────────────┘
             │
             ▼
┌──────────────────────────────────┐
│ 7. Backend Response              │
│    LoginResponseDTO              │
│    {                             │
│      "token": "...",             │
│      "userId": "...",            │
│      "role": "STUDENT",          │
│      "name": "..."               │
│    }                             │
└────────────┬─────────────────────┘
             │
             ▼
┌──────────────────────────────────┐
│ 8. Axios Interceptor             │
│    (Response)                    │
│    Checks status code            │
│    Returns response if 200       │
└────────────┬─────────────────────┘
             │
             ▼
┌──────────────────────────────────┐
│ 9. Frontend Login Page           │
│    Receives token response       │
│    localStorage.setItem("token") │
│    localStorage.setItem("role")  │
│    Clear loading state           │
└────────────┬─────────────────────┘
             │
             ▼
┌──────────────────────────────────┐
│ 10. React Router Navigation      │
│     navigate("/exams")           │
│     Route renders /exams         │
│     PrivateRoute validates token │
│     and role                     │
└────────────┬─────────────────────┘
             │
             ▼
┌──────────────────────────────────┐
│ 11. Protected Component Renders  │
│     Exams.tsx loads             │
│     Makes API request to /exams │
└────────────┬─────────────────────┘
             │
             ├─ GET /exams
             │ Auth: Bearer <token>
             │
             ▼
┌──────────────────────────────────┐
│ 12. Axios Interceptor            │
│     (Protected Request)          │
│     Reads token from localStorage│
│     Adds Authorization header    │
└────────────┬─────────────────────┘
             │
             ├─ GET /exams
             │ Authorization: Bearer <token>
             │
             ▼
┌──────────────────────────────────┐
│ 13. JwtAuthenticationFilter      │
│     Extracts token from header   │
│     Validates signature          │
│     Checks expiration            │
│     Sets Spring Security context │
└────────────┬─────────────────────┘
             │
             ▼
┌──────────────────────────────────┐
│ 14. Spring Security Authorization│
│     Checks @PreAuthorize         │
│     Verifies STUDENT role        │
└────────────┬─────────────────────┘
             │
             ▼
┌──────────────────────────────────┐
│ 15. Controller Method Executes   │
│     Queries database             │
│     Returns exam list            │
└────────────┬─────────────────────┘
             │
             ▼
┌──────────────────────────────────┐
│ 16. Response Sent to Frontend    │
│     [Exam1, Exam2, ...]         │
│     Status: 200 OK               │
└────────────┬─────────────────────┘
             │
             ▼
┌──────────────────────────────────┐
│ 17. Frontend Receives Data       │
│     Displays exams in UI         │
│     Successful!                  │
└──────────────────────────────────┘
```

---

## File Structure

```
Online_Exam__Result_Management_System/
├── pom.xml (MODIFIED - Added JWT dependencies)
├── src/
│   └── main/
│       ├── java/com/example/demo/
│       │   ├── security/
│       │   │   ├── JwtUtil.java (NEW)
│       │   │   ├── JwtAuthenticationFilter.java (NEW)
│       │   │   └── SecurityConfig.java (NEW)
│       │   ├── controllers/
│       │   │   ├── StudentController.java (MODIFIED)
│       │   │   └── TeacherController.java (MODIFIED)
│       │   ├── services/
│       │   │   └── StudentService.java (MODIFIED)
│       │   ├── dtos/
│       │   │   ├── LoginRequestDTO.java (NEW)
│       │   │   └── LoginResponseDTO.java (NEW)
│       │   └── exceptions/
│       │       └── GlobalExceptionHandler.java (MODIFIED)
│       └── resources/
│           └── application.properties (MODIFIED)

online_exam_results_management/
├── src/
│   └── main.tsx
│   └── api/
│   │   ├── axiosInstance.ts (MODIFIED)
│   │   └── teacherApi.ts (MODIFIED)
│   ├── components/
│   │   ├── PrivateRoute.tsx (NEW)
│   │   └── Navbar.tsx (MODIFIED)
│   ├── pages/
│   │   ├── Login.tsx (MODIFIED)
│   │   └── teacher/
│   │       └── TeacherLogin.tsx (MODIFIED)
│   └── routes/
│       └── router.tsx (MODIFIED)
```

---

**Total Implementation Summary:**
- Backend Files Created: 5
- Backend Files Modified: 6
- Frontend Files Created: 1
- Frontend Files Modified: 6
- **Documentation: 6 comprehensive guides**
