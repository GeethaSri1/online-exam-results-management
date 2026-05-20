# JWT Authentication - Detailed Explanation

## Table of Contents
1. [Overview](#overview)
2. [JWT Structure](#jwt-structure)
3. [Complete Authentication Flow](#complete-authentication-flow)
4. [Detailed Code Explanation](#detailed-code-explanation)
5. [Where JWT is Used](#where-jwt-is-used)
6. [Step-by-Step Process](#step-by-step-process)

---

## Overview

**JWT (JSON Web Token)** is a secure, stateless way to authenticate users. Instead of storing sessions on the server, the server creates a signed token that the client stores and sends with every request.

### Why JWT?
- **Stateless**: No server-side session storage needed
- **Secure**: Tokens are cryptographically signed
- **Scalable**: Works well with microservices and distributed systems
- **Efficient**: Reduces database queries for authentication

---

## JWT Structure

A JWT has 3 parts separated by dots (`.`):

```
eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIyMUJGQUIwNUQ1Iiwicm9sZSI6IlNUVURFTlQiLCJlbWFpbCI6InRlc3RAZ21haWwuY29tIiwiaWF0IjoxNjQ2MTM1Njc4LCJleHAiOjE2NDYxMzkyNzh9.signature123

[    HEADER    ].[           PAYLOAD           ].[   SIGNATURE   ]
```

### Part 1: HEADER
```json
{
  "alg": "HS256",      // Algorithm used for signing
  "typ": "JWT"         // Token type
}
```

### Part 2: PAYLOAD (Claims)
```json
{
  "sub": "21BFAB05D5",      // Subject (User ID)
  "role": "STUDENT",         // User role
  "email": "test@gmail.com", // User email
  "iat": 1646135678,         // Issued At (timestamp)
  "exp": 1646139278          // Expiration (timestamp - 1 hour later)
}
```

### Part 3: SIGNATURE
```
HMACSHA256(
  base64UrlEncode(header) + "." +
  base64UrlEncode(payload),
  "mySecretKeyThatIsAtLeast32CharactersLongForHS256Algorithm"
)
```

The signature ensures that the token hasn't been tampered with. Only the server knows the secret key.

---

## Complete Authentication Flow

```
┌─────────────────────────────────────────────────────────────────┐
│                    AUTHENTICATION FLOW                          │
└─────────────────────────────────────────────────────────────────┘

┌──────────────┐                              ┌──────────────┐
│   FRONTEND   │                              │   BACKEND    │
│  (React App) │                              │ (Spring Boot)│
└──────────────┘                              └──────────────┘
       │                                               │
       │  1. User enters credentials (Roll #, Email)  │
       │                                               │
       │  2. POST /students/login                     │
       │  {userId: "21BFAB05D5", password: "email"}   │
       ├──────────────────────────────────────────────>│
       │                                               │
       │                                     3. Validate credentials
       │                                        (Check database)
       │                                               │
       │                                     4. If valid:
       │                                        Generate JWT Token
       │                                               │
       │  5. Return 200 OK                           │
       │  {                                          │
       │    token: "eyJhbGc...",                     │
       │    userId: "21BFAB05D5",                    │
       │    role: "STUDENT",                         │
       │    name: "John Doe"                         │
       │  }                                          │
       │<──────────────────────────────────────────────┤
       │                                               │
       │ 6. Store token in localStorage               │
       │    localStorage.setItem("token", token)      │
       │                                               │
       │ 7. Store user info                           │
       │    localStorage.setItem("userId", userId)    │
       │    localStorage.setItem("role", role)        │
       │    localStorage.setItem("userName", name)    │
       │                                               │
       │ 8. Redirect to /exams (Protected Page)       │
       │                                               │
       │ 9. GET /exams                                │
       │    Header: Authorization: Bearer eyJhbGc...  │
       ├──────────────────────────────────────────────>│
       │                                               │
       │                                     10. JwtAuthenticationFilter
       │                                         intercepts request
       │                                               │
       │                                     11. Extract token from
       │                                         Authorization header
       │                                               │
       │                                     12. Validate token:
       │                                         - Check signature
       │                                         - Check expiration
       │                                               │
       │                                     13. Extract claims:
       │                                         - userId
       │                                         - role
       │                                               │
       │                                     14. Create UsernamePassword
       │                                         AuthenticationToken
       │                                               │
       │                                     15. Set in SecurityContext
       │                                               │
       │                                     16. Process request
       │                                        (User is authenticated)
       │                                               │
       │  17. Return 200 OK                           │
       │  [List of exams]                             │
       │<──────────────────────────────────────────────┤
       │                                               │
       └────────────────────────────────────────────────┘
```

---

## Detailed Code Explanation

### 1. Backend: JwtUtil.java
**Location**: `Online_Exam__Result_Management_System/src/main/java/com/example/demo/security/JwtUtil.java`

#### Purpose
Utility class for creating, validating, and extracting information from JWT tokens.

#### Key Methods

##### A. generateToken() - Creating JWT
```java
public String generateToken(String userId, String email, String role) {
    // Create claims (custom data to include in token)
    Map<String, Object> claims = new HashMap<>();
    claims.put("role", role);        // Add role claim
    claims.put("email", email);      // Add email claim

    log.debug("Generating JWT token for userId: {}, role: {}", userId, role);
    return createToken(claims, userId);  // Create and sign token
}
```

**What happens:**
- Takes user info (userId, email, role)
- Creates a Map of claims (custom data)
- Passes to createToken()

##### B. createToken() - Signing JWT
```java
private String createToken(Map<String, Object> claims, String subject) {
    Date now = new Date();
    Date expiryDate = new Date(now.getTime() + expirationTime);  // 1 hour from now

    SecretKey key = Keys.hmacShaKeyFor(secretKey.getBytes());    // Get signing key

    return Jwts.builder()
        .claims(claims)                          // Add custom claims
        .subject(subject)                        // Add userId as subject
        .issuedAt(now)                           // Add issued time
        .expiration(expiryDate)                  // Add expiration time
        .signWith(key, SignatureAlgorithm.HS256) // Sign with HMAC SHA256
        .compact();                              // Create final token string
}
```

**What happens:**
1. Get current time and calculate expiration (now + 1 hour)
2. Get secret key from configuration
3. Build JWT with:
   - Custom claims (role, email)
   - Subject (userId)
   - Timestamps
   - Signature (using secret key + HS256 algorithm)
4. Return token as String

##### C. extractUserId() - Getting User ID from Token
```java
public String extractUserId(String token) {
    return extractAllClaims(token).getSubject();  // Get subject (userId)
}
```

**What happens:**
- Parses token and extracts the "subject" field (which is the userId)

##### D. extractRole() - Getting Role from Token
```java
public String extractRole(String token) {
    return (String) extractAllClaims(token).get("role");  // Get role claim
}
```

**What happens:**
- Parses token and gets the "role" field from claims

##### E. isTokenValid() - Validating Token
```java
public boolean isTokenValid(String token) {
    try {
        Jwts.parser()
            .verifyWith(Keys.hmacShaKeyFor(secretKey.getBytes()))  // Use secret key
            .build()
            .parseSignedClaims(token);  // Parse and verify signature
        return !isTokenExpired(token);  // Check if not expired
    } catch (Exception e) {
        log.warn("Invalid JWT token: {}", e.getMessage());
        return false;  // If signature is invalid or any error, return false
    }
}
```

**What happens:**
1. Try to parse the token using secret key
2. If signature is invalid → Exception → return false
3. If signature is valid → check if token is expired
4. Return true only if valid AND not expired

---

### 2. Backend: JwtAuthenticationFilter.java
**Location**: `Online_Exam__Result_Management_System/src/main/java/com/example/demo/security/JwtAuthenticationFilter.java`

#### Purpose
Intercepts every HTTP request and validates JWT token.

#### Key Method: doFilterInternal()
```java
@Override
protected void doFilterInternal(HttpServletRequest request, 
                                HttpServletResponse response, 
                                FilterChain filterChain)
        throws ServletException, IOException {
    try {
        // 1. Extract token from Authorization header
        String token = extractTokenFromRequest(request);
        // Expected format: "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."

        // 2. If token exists AND is valid
        if (StringUtils.hasText(token) && jwtUtil.isTokenValid(token)) {
            
            // 3. Extract user information from token
            String userId = jwtUtil.extractUserId(token);
            String role = jwtUtil.extractRole(token);

            log.debug("JWT validated for userId: {}, role: {}", userId, role);

            // 4. Create authorities from role
            Collection<GrantedAuthority> authorities = new ArrayList<>();
            authorities.add(new SimpleGrantedAuthority("ROLE_" + role));
            // This creates "ROLE_STUDENT" or "ROLE_TEACHER"

            // 5. Create authentication token
            UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(userId, null, authorities);

            // 6. Set in security context (marks request as authenticated)
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }
    } catch (Exception ex) {
        log.error("Could not set user authentication: {}", ex.getMessage());
    }

    // 7. Continue to next filter/controller
    filterChain.doFilter(request, response);
}
```

**Step-by-step execution:**

```
1. extractTokenFromRequest(request)
   └─> Looks for "Authorization: Bearer [token]" header
       If found, returns the token part (removes "Bearer " prefix)
       If not found, returns null

2. StringUtils.hasText(token)
   └─> Checks if token is not null and not empty

3. jwtUtil.isTokenValid(token)
   └─> Validates signature with secret key
       Checks if not expired
       Returns true/false

4. If both conditions are true:
   └─> Extract userId and role from token claims
   
5. Create GrantedAuthority
   └─> "STUDENT" → "ROLE_STUDENT"
       "TEACHER" → "ROLE_TEACHER"

6. Create UsernamePasswordAuthenticationToken
   └─> Principal: userId
       Credentials: null (we're not storing password)
       Authorities: [ROLE_STUDENT] or [ROLE_TEACHER]

7. SecurityContextHolder.setAuthentication()
   └─> Marks request as AUTHENTICATED
       Spring can now check user roles with @PreAuthorize or security rules

8. filterChain.doFilter()
   └─> Pass request to next filter (either another filter or the controller)
```

---

### 3. Backend: SecurityConfig.java
**Location**: `Online_Exam__Result_Management_System/src/main/java/com/example/demo/security/SecurityConfig.java`

#### Purpose
Configure which endpoints are public, which need authentication, and which need specific roles.

#### Key Configuration
```java
@Bean
public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    http
        // Disable CSRF - not needed for stateless JWT
        .csrf(csrf -> csrf.disable())
        
        // Enable CORS for localhost:5173
        .cors(cors -> cors.configurationSource(corsConfigurationSource()))
        
        // Stateless sessions - no SessionId stored
        .sessionManagement(session -> 
            session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        
        // Authorization rules
        .authorizeHttpRequests(authz -> authz
            
            // PUBLIC endpoints (no authentication needed)
            .requestMatchers(
                "/students",              // Register student
                "/teachers",              // Register teacher
                "/students/login",        // Student login
                "/teachers/login"         // Teacher login
            ).permitAll()
            
            // STUDENT ONLY endpoints
            .requestMatchers(
                "/questions/examattempt/**"  // Get questions for exam attempt
            ).hasRole("STUDENT")
            
            // TEACHER ONLY endpoints
            .requestMatchers(
                "/teachers/**"            // All teacher endpoints
            ).hasRole("TEACHER")
            
            // BOTH roles can access
            .requestMatchers("/exams/**").hasAnyRole("STUDENT", "TEACHER")
            
            // All other requests require authentication
            .anyRequest().authenticated()
        )
        
        // Add JWT filter before UsernamePasswordAuthenticationFilter
        .addFilterBefore(jwtAuthenticationFilter, 
                         UsernamePasswordAuthenticationFilter.class);
    
    return http.build();
}
```

**How it works:**

```
Request comes in
    ↓
Does URL match a permitAll() pattern?
    ├─ YES → Allow without authentication
    └─ NO → Go to next check
    ↓
Is request authenticated? (JwtAuthenticationFilter set authentication)
    ├─ NO → Return 401 Unauthorized
    └─ YES → Go to next check
    ↓
Does user's role match required role?
    ├─ NO → Return 403 Forbidden
    └─ YES → Allow request through to controller
```

---

### 4. Frontend: axiosInstance.ts
**Location**: `online_exam_results_management/src/api/axiosInstance.ts`

#### Purpose
Centralized Axios instance that automatically adds JWT token to every API request.

#### Code
```typescript
import axios from "axios";

const axiosInstance = axios.create({
  baseURL: "http://localhost:8080",
  headers: {
    "Content-Type": "application/json"
  }
});

/**
 * REQUEST INTERCEPTOR
 * Runs BEFORE every request is sent
 * Automatically adds JWT token to Authorization header
 */
axiosInstance.interceptors.request.use(
  (config) => {
    // Get token from localStorage
    const token = localStorage.getItem("token");

    // If token exists, add to Authorization header
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    // If no token, header is not modified

    return config;  // Modified config
  },
  (error) => {
    return Promise.reject(error);
  }
);

/**
 * RESPONSE INTERCEPTOR
 * Runs AFTER response is received
 * Handles 401/403 errors
 */
axiosInstance.interceptors.response.use(
  (response) => {
    return response;  // Return response as-is if successful
  },
  (error) => {
    if (error.response?.status === 401 || error.response?.status === 403) {
      console.warn("Authentication error:", error.response.status);
      // Note: We don't clear token here - let PrivateRoute handle redirects
    }
    return Promise.reject(error);  // Let component handle error
  }
);

export default axiosInstance;
```

**How interceptors work:**

```
[REQUEST FLOW]
Frontend code calls: axiosInstance.get("/exams")
    ↓
REQUEST INTERCEPTOR runs
    ├─ Get token from localStorage
    ├─ Add to Authorization header: "Bearer [token]"
    └─ Send modified request to backend
    ↓
Backend JwtAuthenticationFilter receives request
    ├─ Extracts token from Authorization header
    ├─ Validates token
    └─ Sets authentication in SecurityContext
    ↓
Backend SecurityConfig checks authorization
    ├─ Does user have required role?
    └─ Allow or Deny
    ↓
Controller processes request and returns response
    ↓
RESPONSE INTERCEPTOR runs
    ├─ If status is 401/403: Log warning
    ├─ If status is 200: Return response
    └─ Pass to component's error handler
```

---

### 5. Frontend: Login.tsx
**Location**: `online_exam_results_management/src/pages/Login.tsx`

#### Purpose
Student login page - accepts credentials and stores JWT token.

#### Code
```typescript
const login = async () => {
  try {
    setError("");
    setLoading(true);

    // 1. Send login request
    const res = await axios.post("http://localhost:8080/students/login", {
      userId: rollNumber,
      password: email  // Using email as password
    });

    // 2. Destructure response
    const { token, userId, role, name } = res.data;

    // 3. Store JWT token
    localStorage.setItem("token", token);
    
    // 4. Store user info
    localStorage.setItem("userId", userId);
    localStorage.setItem("role", role);
    localStorage.setItem("userName", name);

    // 5. Redirect to exams
    navigate("/exams");
    
  } catch (err: any) {
    setError(err.response?.data?.message || "Login failed");
  } finally {
    setLoading(false);
  }
};
```

**Execution flow:**
```
1. User enters roll number and email
   ↓
2. Click login button
   ↓
3. Call POST /students/login with credentials
   ↓
4. Backend validates and returns JWT token
   ↓
5. Store token in localStorage (persistent storage)
   ↓
6. Navigate to /exams page (Protected route)
   ↓
7. When making API calls to /exams:
   ├─ axiosInstance interceptor runs
   ├─ Adds token to Authorization header
   └─ Backend authenticates request
```

---

### 6. Frontend: StudentController.java
**Location**: `Online_Exam__Result_Management_System/src/main/java/com/example/demo/controllers/StudentController.java`

#### Login Endpoint
```java
@PostMapping("/login")
public ResponseEntity<LoginResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) {
    log.info("Login attempt for student with rollNumber={}", request.getUserId());
    
    // 1. Authenticate student (verify credentials)
    Student student = studentService.login(request.getUserId(), request.getPassword());
    // If credentials are wrong, studentService.login() throws exception
    
    // 2. If we reach here, student is authenticated
    // 3. Generate JWT token with student info
    String token = jwtUtil.generateToken(
        student.getRollNumber(),  // userId
        student.getEmail(),       // email
        "STUDENT"                 // role
    );
    
    // 4. Build response with token
    LoginResponseDTO response = new LoginResponseDTO(
        token,
        student.getRollNumber(),
        student.getEmail(),
        "STUDENT",
        student.getStudentName()
    );
    
    log.info("Student login successful | rollNumber={}", student.getRollNumber());
    return ResponseEntity.ok(response);
}
```

**Process:**
```
1. Frontend sends POST /students/login
   {
     "userId": "21BFAB05D5",
     "password": "student@email.com"
   }

2. Backend receives request in login() method

3. StudentService.login(userId, password)
   ├─ Find student by roll number in database
   ├─ Compare password with stored password
   ├─ If wrong: throw exception (caught by @ExceptionHandler)
   └─ If correct: return Student object

4. If we reach line with generateToken(), authentication succeeded

5. JwtUtil.generateToken() creates JWT token
   ├─ Create claims: {role: "STUDENT", email: "..."}
   ├─ Set subject: "21BFAB05D5"
   ├─ Sign with secret key
   └─ Return signed token string

6. Build LoginResponseDTO with token + user info

7. Return 200 OK with response

8. Frontend receives response and stores token in localStorage
```

---

## Where JWT is Used

### 1. **Login Endpoints** (JWT Creation)
- `POST /students/login` - Generate JWT for student
- `POST /teachers/login` - Generate JWT for teacher
- **File**: `StudentController.java`, `TeacherController.java`
- **Purpose**: Create token after validating credentials

### 2. **JwtAuthenticationFilter** (JWT Validation)
- **File**: `JwtAuthenticationFilter.java`
- **When**: EVERY HTTP request
- **What**: Extracts token from request header, validates it, sets authentication

### 3. **Secured Endpoints** (JWT Required)
```java
// STUDENT can access
GET /exams                          // List exams
GET /questions/examattempt/{examId} // Get exam questions
POST /examAttempt                   // Submit exam
GET /examAttempt/{attemptId}        // View attempt result

// TEACHER can access
GET /teachers/**                    // All teacher endpoints
POST /teachers/exams                // Create exam
GET /teachers/exams/{examId}/results // View exam results
POST /questions                     // Add questions

// BOTH can access
GET /exams/{examId}                 // Get exam details
```

### 4. **Frontend API Calls** (JWT Attachment)
- **File**: `axiosInstance.ts`
- **When**: Every axios request
- **What**: Automatically adds token to Authorization header

### 5. **Login Page** (JWT Storage)
- **File**: `Login.tsx`, `TeacherLogin.tsx`
- **When**: After successful login
- **What**: Store token in localStorage

---

## Step-by-Step Process

### Complete Journey: Student Taking an Exam

```
┌─────────────────────────────────────────────────────────────────┐
│            COMPLETE USER JOURNEY WITH JWT                       │
└─────────────────────────────────────────────────────────────────┘

STEP 1: STUDENT VISITS APPLICATION
┌────────────────────┐
│   localhost:5173   │
└────────────────────┘
        ↓
    No token in localStorage
        ↓
    PrivateRoute redirects to /login
        ↓
    Login page displayed


STEP 2: STUDENT ENTERS CREDENTIALS
┌─────────────────────────────────────────┐
│  Roll Number: 21BFAB05D5                │
│  Email: student@example.com             │
│                                         │
│  [LOGIN BUTTON]                         │
└─────────────────────────────────────────┘


STEP 3: FRONTEND SENDS LOGIN REQUEST
┌────────────────────────────────────────┐
│  POST http://localhost:8080/students/  │
│           login                        │
│                                        │
│  Body: {                               │
│    "userId": "21BFAB05D5",             │
│    "password": "student@example.com"   │
│  }                                     │
└────────────────────────────────────────┘


STEP 4: BACKEND VALIDATES CREDENTIALS
┌─────────────────────────────────────┐
│  StudentController.login()           │
│       ↓                              │
│  studentService.login()              │
│       ↓                              │
│  Find in database: Student           │
│       ↓                              │
│  Compare password                    │
│       ↓                              │
│  If wrong → Exception                │
│  If correct → Return Student object  │
└─────────────────────────────────────┘


STEP 5: GENERATE JWT TOKEN
┌──────────────────────────────────────┐
│  jwtUtil.generateToken(              │
│    "21BFAB05D5",      // userId      │
│    "student@....",    // email       │
│    "STUDENT"          // role        │
│  )                                   │
│       ↓                              │
│  Create Map with claims:             │
│  {                                   │
│    "role": "STUDENT",                │
│    "email": "student@..."            │
│  }                                   │
│       ↓                              │
│  jwtUtil.createToken()               │
│       ↓                              │
│  Header: {alg: "HS256", typ: "JWT"}  │
│  Payload: {sub: "21BFAB05D5",        │
│            role: "STUDENT",          │
│            email: "...",             │
│            iat: 1234567,             │
│            exp: 1234567 + 3600000}   │
│  Signature: HMACSHA256(...)          │
│       ↓                              │
│  Return: eyJhbGciOiJIUzI1NiIsInR5... │
└──────────────────────────────────────┘


STEP 6: FRONTEND RECEIVES TOKEN
┌────────────────────────────────┐
│  Response 200 OK:              │
│  {                             │
│    "token": "eyJhbGc...",      │
│    "userId": "21BFAB05D5",     │
│    "role": "STUDENT",          │
│    "name": "John Doe"          │
│  }                             │
│       ↓                        │
│  Store in localStorage:        │
│  localStorage.setItem(         │
│    "token",                    │
│    "eyJhbGc..."               │
│  )                             │
│       ↓                        │
│  Redirect to /exams            │
└────────────────────────────────┘


STEP 7: NAVIGATE TO EXAMS (PROTECTED PAGE)
┌──────────────────────┐
│   PrivateRoute       │
│       ↓              │
│ Check localStorage   │
│ for token            │
│       ↓              │
│ Token exists!        │
│       ↓              │
│ Render /exams page   │
└──────────────────────┘


STEP 8: FETCH EXAM LIST
┌────────────────────────────────────────┐
│  axiosInstance.get("/exams")           │
│                                        │
│  REQUEST INTERCEPTOR runs:             │
│  ├─ Get token from localStorage        │
│  ├─ Set Authorization header:          │
│  │  "Bearer eyJhbGc..."                │
│  └─ Send request                       │
│                                        │
│  Frontend sends:                       │
│  GET /exams                            │
│  Header: Authorization: Bearer eyJ...  │
└────────────────────────────────────────┘


STEP 9: BACKEND RECEIVES & VALIDATES TOKEN
┌──────────────────────────────────────┐
│  JwtAuthenticationFilter              │
│       ↓                               │
│  Extract from header:                 │
│  "eyJhbGciOiJIUzI1NiIsInR5..."       │
│       ↓                               │
│  jwtUtil.isTokenValid(token)          │
│       ├─ Parse token with secret key  │
│       ├─ If signature invalid → false │
│       ├─ If expired → false           │
│       └─ Otherwise → true             │
│       ↓                               │
│  Extract userId: "21BFAB05D5"         │
│  Extract role: "STUDENT"              │
│       ↓                               │
│  Create authorities: [ROLE_STUDENT]   │
│       ↓                               │
│  Create UsernamePasswordAuth Token    │
│       ↓                               │
│  SecurityContextHolder.setAuth()      │
│  (Mark request as authenticated)      │
│       ↓                               │
│  Continue to SecurityConfig rules     │
│       ↓                               │
│  URL matches: /exams/**               │
│  Required role: STUDENT or TEACHER    │
│  User role: STUDENT                   │
│  Result: ALLOWED ✓                    │
└──────────────────────────────────────┘


STEP 10: CONTROLLER PROCESSES REQUEST
┌─────────────────────────────────────┐
│  ExamController.getExams()           │
│       ↓                              │
│  Query database for exams            │
│       ↓                              │
│  Return list of exams                │
└─────────────────────────────────────┘


STEP 11: FRONTEND RECEIVES EXAM LIST
┌───────────────────────────────────────┐
│  Response 200 OK:                     │
│  [                                    │
│    {                                  │
│      "id": "exam1",                   │
│      "name": "Math Final",            │
│      "totalQuestions": 10             │
│    },                                 │
│    ...                                │
│  ]                                    │
│       ↓                               │
│  RESPONSE INTERCEPTOR runs:           │
│  ├─ Status is 200: OK                 │
│  └─ Return response as-is             │
│       ↓                               │
│  Display exams on page                │
└───────────────────────────────────────┘


STEP 12: STUDENT CLICKS "ATTEMPT EXAM"
┌──────────────────────────────────────┐
│  axiosInstance.get(                  │
│    "/questions/examattempt/exam1"    │
│  )                                   │
│       ↓                               │
│  REQUEST INTERCEPTOR:                │
│  ├─ Add Authorization: Bearer ...    │
│       ↓                               │
│  Backend validates token again       │
│  (Same as STEP 9)                    │
│       ↓                               │
│  URL: /questions/examattempt/exam1   │
│  Required: STUDENT role              │
│  User: STUDENT role                  │
│  Result: ALLOWED ✓                   │
│       ↓                               │
│  Return exam questions               │
└──────────────────────────────────────┘


STEP 13: STUDENT SUBMITS EXAM
┌─────────────────────────────────────┐
│  axiosInstance.post("/examAttempt",  │
│    {                                 │
│      examId: "exam1",                │
│      answers: [...],                 │
│      score: 8                        │
│    }                                 │
│  )                                   │
│       ↓                               │
│  Same flow as above:                 │
│  ├─ Add token to header              │
│  ├─ Backend validates token          │
│  ├─ Check authorization              │
│  └─ Store exam attempt in DB         │
│       ↓                               │
│  Response: Attempt saved             │
└─────────────────────────────────────┘


STEP 14: TOKEN EXPIRATION
┌──────────────────────────────────┐
│  Default expiration: 1 hour      │
│                                  │
│  After 1 hour, if student makes  │
│  a request:                      │
│                                  │
│  JwtAuthenticationFilter:        │
│  ├─ Extract token from header    │
│  ├─ jwtUtil.isTokenExpired()     │
│  ├─ Returns TRUE (expired)       │
│  └─ isTokenValid() returns FALSE │
│       ↓                          │
│  Token not set in SecurityContext│
│       ↓                          │
│  Request proceeds UNAUTHENTICATED│
│       ↓                          │
│  URL requires STUDENT role       │
│  User has NO role               │
│  Result: DENIED (401/403)        │
│       ↓                          │
│  Frontend gets 401 error         │
│       ↓                          │
│  PrivateRoute:                   │
│  ├─ Check localStorage token     │
│  ├─ Try to use it                │
│  ├─ Get 401 error                │
│  ├─ Clear token from localStorage│
│  └─ Redirect to /login           │
└──────────────────────────────────┘
```

---

## Security Features

### 1. **Token Signature**
- Only backend with secret key can create/validate tokens
- If frontend modifies token, signature becomes invalid
- `isTokenValid()` will return false

### 2. **Token Expiration**
- Token expires after 1 hour
- Can't use expired token even if signature is valid
- Need to login again to get new token

### 3. **Role-Based Access Control**
- Token contains role ("STUDENT" or "TEACHER")
- SecurityConfig enforces role-based authorization
- User can't access endpoints they're not authorized for

### 4. **Stateless Authentication**
- No session stored on server
- Each request includes all needed info (in token)
- Scalable for distributed systems

### 5. **HTTPS Recommendation** (Production)
- Always use HTTPS in production
- Prevents token from being intercepted in transit
- Current setup uses HTTP for development only

---

## Configuration

### JWT Secret Key
**File**: `application.properties`
```properties
jwt.secret=mySecretKeyThatIsAtLeast32CharactersLongForHS256Algorithm
jwt.expiration=3600000  # 1 hour in milliseconds
```

- Secret must be at least 32 characters for HS256
- Never hardcode in production; use environment variables
- Same secret used for signing AND validating tokens

### Database Storage
Credentials are stored in MongoDB:
```javascript
// Students collection
{
  "_id": "21BFAB05D5",
  "rollNumber": "21BFAB05D5",
  "email": "student@example.com",
  "password": "hashed_password",
  "studentName": "John Doe"
}

// Teachers collection
{
  "_id": "teacher1",
  "teacherId": "teacher1",
  "name": "Prof. Smith",
  "password": "hashed_password"
}
```

---

## Summary

| Component | Purpose | File |
|-----------|---------|------|
| **JwtUtil** | Create & validate tokens | `security/JwtUtil.java` |
| **JwtAuthenticationFilter** | Validate every request | `security/JwtAuthenticationFilter.java` |
| **SecurityConfig** | Authorization rules | `security/SecurityConfig.java` |
| **axiosInstance** | Auto-attach token to requests | `api/axiosInstance.ts` |
| **Login Page** | Accept credentials, store token | `pages/Login.tsx` |
| **Controller** | Generate token after login | `controllers/StudentController.java` |

