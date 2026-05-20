# JWT Authentication - API Specification

## Base URL
```
http://localhost:8080
```

---

## Authentication Endpoints

### 1. Student Registration
**Endpoint:** `POST /students`  
**Authentication:** ❌ Not Required  
**Role:** N/A

**Request:**
```json
{
  "rollNumber": "21MH1A0463",
  "studentName": "John Doe",
  "email": "john@example.com",
  "yearOfStudy": "3rd Year",
  "isActive": true
}
```

**Response (201 Created):**
```json
{
  "id": "507f1f77bcf86cd799439011",
  "rollNumber": "21MH1A0463",
  "studentName": "John Doe",
  "email": "john@example.com",
  "yearOfStudy": "3rd Year",
  "isActive": true,
  "isDeleted": false
}
```

**Error Responses:**
- **400 Bad Request:** Validation failed
- **409 Conflict:** Roll number already exists

---

### 2. Student Login (Get JWT Token)
**Endpoint:** `POST /students/login`  
**Authentication:** ❌ Not Required  
**Role:** N/A

**Request:**
```json
{
  "userId": "21MH1A0463",
  "password": "john@example.com"
}
```

**Response (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIyMU1IMUEwNDYzIiwicm9sZSI6IlNUVURFTlQiLCJlbWFpbCI6ImpvaG5AZXhhbXBsZS5jb20iLCJpYXQiOjE3MDY0Mjk0MDAsImV4cCI6MTcwNjQzMzAwMH0.signature",
  "userId": "21MH1A0463",
  "email": "john@example.com",
  "role": "STUDENT",
  "name": "John Doe"
}
```

**Error Responses:**
- **400 Bad Request:** Invalid credentials
  ```json
  {
    "timestamp": "2025-01-28T10:30:00",
    "error": "Unauthorized Details",
    "message": "Student not found with roll number: 21MH1A0463"
  }
  ```
- **404 Not Found:** Student not found or inactive

---

### 3. Teacher Registration
**Endpoint:** `POST /teachers`  
**Authentication:** ❌ Not Required  
**Role:** N/A

**Request:**
```json
{
  "teacherId": "T001",
  "name": "Ms. Sarah Smith",
  "password": "securepassword123",
  "active": true
}
```

**Response (200 OK):**
```json
{
  "id": "507f1f77bcf86cd799439012",
  "teacherId": "T001",
  "name": "Ms. Sarah Smith",
  "password": "securepassword123",
  "active": true,
  "isDeleted": false
}
```

**Error Responses:**
- **400 Bad Request:** Validation failed
- **409 Conflict:** Teacher ID already exists

---

### 4. Teacher Login (Get JWT Token)
**Endpoint:** `POST /teachers/login`  
**Authentication:** ❌ Not Required  
**Role:** N/A

**Request:**
```json
{
  "userId": "T001",
  "password": "securepassword123"
}
```

**Response (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJUMDAxIiwicm9sZSI6IlRFQUNIRVIiLCJlbWFpbCI6IlQwMDEiLCJpYXQiOjE3MDY0Mjk0MDAsImV4cCI6MTcwNjQzMzAwMH0.signature",
  "userId": "T001",
  "email": "T001",
  "role": "TEACHER",
  "name": "Ms. Sarah Smith"
}
```

**Error Responses:**
- **400 Bad Request:** Invalid credentials
  ```json
  {
    "timestamp": "2025-01-28T10:30:00",
    "error": "Unauthorized Details",
    "message": "Invalid teacher"
  }
  ```

---

## Student Endpoints

### 1. Get All Students
**Endpoint:** `GET /students`  
**Authentication:** ✅ Required (JWT Token)  
**Required Role:** Any authenticated user

**Request Headers:**
```
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

**Response (200 OK):**
```json
[
  {
    "id": "507f1f77bcf86cd799439011",
    "rollNumber": "21MH1A0463",
    "studentName": "John Doe",
    "email": "john@example.com",
    "yearOfStudy": "3rd Year",
    "isActive": true,
    "isDeleted": false
  },
  {
    "id": "507f1f77bcf86cd799439012",
    "rollNumber": "21MH1A0464",
    "studentName": "Jane Smith",
    "email": "jane@example.com",
    "yearOfStudy": "2nd Year",
    "isActive": true,
    "isDeleted": false
  }
]
```

**Error Responses:**
- **401 Unauthorized:** Missing or invalid token
- **403 Forbidden:** Insufficient permissions

---

### 2. Get Student by Roll Number
**Endpoint:** `GET /students/{rollNumber}`  
**Authentication:** ✅ Required (JWT Token)  
**Required Role:** Any authenticated user

**Request:**
```
GET /students/21MH1A0463
Authorization: Bearer <token>
```

**Response (200 OK):**
```json
{
  "rollNumber": "21MH1A0463",
  "studentName": "John Doe",
  "email": "john@example.com",
  "yearOfStudy": "3rd Year",
  "isActive": true
}
```

**Error Responses:**
- **404 Not Found:** Student not found
- **401 Unauthorized:** Invalid token

---

### 3. Get Exams (Student View)
**Endpoint:** `GET /exams`  
**Authentication:** ✅ Required (JWT Token)  
**Required Role:** 🎓 STUDENT

**Request:**
```
GET /exams
Authorization: Bearer <token>
```

**Response (200 OK):**
```json
[
  {
    "id": "507f1f77bcf86cd799439020",
    "examName": "Java Fundamentals Quiz",
    "description": "Basic Java concepts",
    "totalQuestions": 10,
    "duration": 30,
    "startDate": "2025-02-01T10:00:00",
    "endDate": "2025-02-01T11:00:00",
    "isActive": true
  }
]
```

**Error Responses:**
- **401 Unauthorized:** Invalid or expired token
- **403 Forbidden:** User is not a STUDENT
  ```json
  {
    "timestamp": "2025-01-28T10:30:00",
    "error": "Access Denied",
    "message": "You do not have permission to access this resource."
  }
  ```

---

### 4. Attempt Exam
**Endpoint:** `POST /students/{rollNumber}/attempts`  
**Authentication:** ✅ Required (JWT Token)  
**Required Role:** 🎓 STUDENT

**Request:**
```json
{
  "rollNumber": "21MH1A0463",
  "examId": "507f1f77bcf86cd799439020"
}
```

**Response (201 Created):**
```json
{
  "id": "507f1f77bcf86cd799439050",
  "student": {
    "rollNumber": "21MH1A0463",
    "studentName": "John Doe"
  },
  "exam": {
    "examName": "Java Fundamentals Quiz"
  },
  "startTime": "2025-01-28T10:30:00",
  "endTime": null,
  "status": "IN_PROGRESS",
  "answers": []
}
```

---

## Teacher Endpoints

### 1. Create Exam
**Endpoint:** `POST /teachers/{teacherId}/exams`  
**Authentication:** ✅ Required (JWT Token)  
**Required Role:** 👨‍🏫 TEACHER

**Request:**
```json
{
  "teacherId": "T001",
  "examName": "Java Fundamentals Quiz",
  "description": "Basic Java concepts",
  "totalQuestions": 10,
  "duration": 30,
  "startDate": "2025-02-01T10:00:00",
  "endDate": "2025-02-01T11:00:00"
}
```

**Response (201 Created):**
```json
{
  "id": "507f1f77bcf86cd799439020",
  "teacherId": "T001",
  "examName": "Java Fundamentals Quiz",
  "description": "Basic Java concepts",
  "totalQuestions": 10,
  "duration": 30,
  "startDate": "2025-02-01T10:00:00",
  "endDate": "2025-02-01T11:00:00",
  "isActive": true
}
```

---

### 2. Add Questions to Exam
**Endpoint:** `POST /teachers/{teacherId}/exams/{examId}/questions`  
**Authentication:** ✅ Required (JWT Token)  
**Required Role:** 👨‍🏫 TEACHER

**Request:**
```json
[
  {
    "questionText": "What is the purpose of the 'final' keyword in Java?",
    "optionA": "To declare a method cannot be overridden",
    "optionB": "To declare a variable cannot be modified",
    "optionC": "To declare a class cannot be extended",
    "optionD": "All of the above",
    "correctAnswer": "D"
  },
  {
    "questionText": "Which of the following is a primitive data type in Java?",
    "optionA": "String",
    "optionB": "int",
    "optionC": "ArrayList",
    "optionD": "Array",
    "correctAnswer": "B"
  }
]
```

**Response (200 OK):**
```json
[
  {
    "id": "507f1f77bcf86cd799439030",
    "questionText": "What is the purpose of the 'final' keyword in Java?",
    "optionA": "To declare a method cannot be overridden",
    "optionB": "To declare a variable cannot be modified",
    "optionC": "To declare a class cannot be extended",
    "optionD": "All of the above",
    "correctAnswer": "D"
  },
  {
    "id": "507f1f77bcf86cd799439031",
    "questionText": "Which of the following is a primitive data type in Java?",
    "optionA": "String",
    "optionB": "int",
    "optionC": "ArrayList",
    "optionD": "Array",
    "correctAnswer": "B"
  }
]
```

---

## Error Handling

### 401 Unauthorized - Invalid/Expired Token
**Status Code:** 401

**Response:**
```json
{
  "timestamp": "2025-01-28T10:30:00",
  "error": "Invalid JWT Token",
  "message": "Token is invalid or expired. Please login again."
}
```

**Causes:**
- Token is missing from Authorization header
- Token has expired (> 1 hour)
- Token signature is invalid
- Token is malformed

---

### 403 Forbidden - Insufficient Role
**Status Code:** 403

**Response:**
```json
{
  "timestamp": "2025-01-28T10:30:00",
  "error": "Access Denied",
  "message": "You do not have permission to access this resource."
}
```

**Causes:**
- User is STUDENT trying to access TEACHER endpoint
- User is TEACHER trying to access STUDENT endpoint

---

### 400 Bad Request - Invalid Credentials
**Status Code:** 400

**Response:**
```json
{
  "timestamp": "2025-01-28T10:30:00",
  "error": "Unauthorized Details",
  "message": "Student not found with roll number: 21MH1A0463"
}
```

**Causes:**
- Roll number doesn't exist
- Email doesn't match
- Teacher ID doesn't exist
- Password is incorrect

---

## Authentication Flow

### Step 1: Login (Get Token)
```
POST /students/login
Content-Type: application/json

{
  "userId": "21MH1A0463",
  "password": "john@example.com"
}

Response:
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "userId": "21MH1A0463",
  "email": "john@example.com",
  "role": "STUDENT",
  "name": "John Doe"
}
```

### Step 2: Store Token (Client)
```javascript
localStorage.setItem("token", response.token);
localStorage.setItem("userId", response.userId);
localStorage.setItem("role", response.role);
localStorage.setItem("userName", response.name);
```

### Step 3: Use Token in Requests
```
GET /exams
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
Content-Type: application/json
```

### Step 4: Server Validates Token
1. Extract token from Authorization header
2. Verify signature using secret key
3. Check expiration date
4. Extract claims (userId, role, email)
5. Verify user role matches endpoint requirement
6. Process request or return 401/403 error

---

## JWT Token Format

### Token Structure
```
eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.
eyJzdWIiOiIyMU1IMUEwNDYzIiwicm9sZSI6IlNUVURFTlQiLCJlbWFpbCI6ImpvaG5AZXhhbXBsZS5jb20iLCJpYXQiOjE3MDY0Mjk0MDAsImV4cCI6MTcwNjQzMzAwMH0.
signature
```

### Header
```json
{
  "alg": "HS256",
  "typ": "JWT"
}
```

### Payload (Student)
```json
{
  "sub": "21MH1A0463",
  "role": "STUDENT",
  "email": "john@example.com",
  "iat": 1706429400,
  "exp": 1706433000
}
```

### Payload (Teacher)
```json
{
  "sub": "T001",
  "role": "TEACHER",
  "email": "T001",
  "iat": 1706429400,
  "exp": 1706433000
}
```

**Claim Meanings:**
- `sub` - Subject (user identifier)
- `role` - User role (STUDENT or TEACHER)
- `email` - User email
- `iat` - Issued at (Unix timestamp)
- `exp` - Expiration (Unix timestamp)

---

## Common cURL Examples

### Student Login
```bash
curl -X POST http://localhost:8080/students/login \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "21MH1A0463",
    "password": "john@example.com"
  }'
```

### Teacher Login
```bash
curl -X POST http://localhost:8080/teachers/login \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "T001",
    "password": "securepassword123"
  }'
```

### Get Exams (with JWT)
```bash
curl -X GET http://localhost:8080/exams \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
```

### Create Exam (with JWT)
```bash
curl -X POST http://localhost:8080/teachers/T001/exams \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..." \
  -H "Content-Type: application/json" \
  -d '{
    "examName": "Java Quiz",
    "description": "Basic Java",
    "totalQuestions": 10,
    "duration": 30,
    "startDate": "2025-02-01T10:00:00",
    "endDate": "2025-02-01T11:00:00"
  }'
```

---

## Rate Limiting & Best Practices

**Recommended for Production:**
- Implement rate limiting on `/students/login` and `/teachers/login`
- Add CAPTCHA after 3 failed login attempts
- Log all authentication attempts
- Implement token refresh mechanism
- Use HTTPS exclusively
- Add request/response logging
- Monitor for suspicious patterns

---

## Version Info
- **JWT Library:** jjwt 0.12.3
- **Algorithm:** HS256 (HMAC with SHA-256)
- **Token Expiration:** 1 hour (3600000 ms)
- **Spring Boot:** 3.5.8
- **Java:** 21

---

**Last Updated:** January 28, 2025  
**Status:** ✅ Production Ready (after configuration)
