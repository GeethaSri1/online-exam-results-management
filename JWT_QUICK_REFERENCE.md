# JWT Implementation - Quick Reference

## What Was Changed

### Backend (Spring Boot)
1. ✅ Added JWT + Spring Security dependencies to `pom.xml`
2. ✅ Created `JwtUtil.java` - Token generation and validation
3. ✅ Created `JwtAuthenticationFilter.java` - Intercepts requests and validates JWT
4. ✅ Created `SecurityConfig.java` - Spring Security configuration with role-based access
5. ✅ Updated `StudentService.java` - Added `login()` method
6. ✅ Updated `StudentController.java` - Added JWT-based login endpoint
7. ✅ Updated `TeacherController.java` - Updated login to return JWT
8. ✅ Created `LoginRequestDTO.java` and `LoginResponseDTO.java`
9. ✅ Updated `GlobalExceptionHandler.java` - Added JWT exception handling
10. ✅ Updated `application.properties` - Added JWT configuration

### Frontend (React + TypeScript)
1. ✅ Updated `axiosInstance.ts` - Added JWT interceptors
2. ✅ Created `PrivateRoute.tsx` - Protected route wrapper
3. ✅ Updated `Login.tsx` - JWT-based student login
4. ✅ Updated `TeacherLogin.tsx` - JWT-based teacher login
5. ✅ Updated `router.tsx` - Protected routes with PrivateRoute
6. ✅ Updated `Navbar.tsx` - Show user info and handle logout
7. ✅ Updated `teacherApi.ts` - Updated login API call

---

## How to Test

### Test Student Login
```bash
# 1. Register a student first (POST /students)
# 2. Try login with endpoint:

POST http://localhost:8080/students/login
Content-Type: application/json

{
  "userId": "21MH1A0463",
  "password": "student@example.com"
}

# Response should include JWT token
```

### Test Protected Route
```bash
# Add token to header:
GET http://localhost:8080/exams
Authorization: Bearer <your-jwt-token>
```

### Frontend Testing
1. Go to http://localhost:5173/login
2. Enter roll number and email
3. Click Login
4. Check localStorage → token should be saved
5. Should be redirected to /exams
6. Try accessing /teacher/create-exam → should redirect to home (wrong role)

---

## Key Files to Review

**Backend Security:**
- [JwtUtil.java](Online_Exam__Result_Management_System/src/main/java/com/example/demo/security/JwtUtil.java)
- [SecurityConfig.java](Online_Exam__Result_Management_System/src/main/java/com/example/demo/security/SecurityConfig.java)
- [JwtAuthenticationFilter.java](Online_Exam__Result_Management_System/src/main/java/com/example/demo/security/JwtAuthenticationFilter.java)

**Frontend Security:**
- [PrivateRoute.tsx](online_exam_results_management/src/components/PrivateRoute.tsx)
- [axiosInstance.ts](online_exam_results_management/src/api/axiosInstance.ts)
- [router.tsx](online_exam_results_management/src/routes/router.tsx)

**Updated Login Pages:**
- [Login.tsx](online_exam_results_management/src/pages/Login.tsx) - Student
- [TeacherLogin.tsx](online_exam_results_management/src/pages/teacher/TeacherLogin.tsx) - Teacher

---

## Default Endpoints

| Method | Endpoint | Auth | Role | Description |
|--------|----------|------|------|-------------|
| POST | /students | ❌ | - | Register student |
| POST | /students/login | ❌ | - | Student login (returns JWT) |
| GET | /exams | ✅ | STUDENT | Get exams for student |
| POST | /teachers | ❌ | - | Register teacher |
| POST | /teachers/login | ❌ | - | Teacher login (returns JWT) |
| POST | /teachers/{id}/exams/{examId}/questions | ✅ | TEACHER | Add questions |

---

## Important Notes

### JWT Secret
**File:** `application.properties`
```properties
jwt.secret=mySecretKeyThatIsAtLeast32CharactersLongForHS256Algorithm
```
⚠️ **Change this in production!** Use a strong random key.

### Token Expiration
Default: 1 hour (3600000 milliseconds)
Modify in `application.properties`:
```properties
jwt.expiration=7200000  # 2 hours
```

### Student Login
- Uses **email** as the password field
- Token is generated and stored in localStorage

### Teacher Login
- Uses **actual password** 
- Token is generated and stored in localStorage

### Protected Routes (Frontend)
All routes except login/register are protected and require:
- Valid JWT token in localStorage
- Correct role (STUDENT for exam routes, TEACHER for teacher routes)

---

## Common Issues & Solutions

| Issue | Solution |
|-------|----------|
| 401 Unauthorized | Token expired or missing. Re-login. |
| 403 Forbidden | User role doesn't match required role. |
| Token not sent in requests | Check axiosInstance.ts interceptor is configured. |
| Logout doesn't work | Check localStorage.clear() in logout function. |
| Can't access student routes as teacher | PrivateRoute checks role - this is expected. |

---

## Next Steps (Optional Enhancements)

1. **Refresh Tokens** - Implement separate refresh token for better security
2. **Password Hashing** - Use BCrypt for password storage
3. **Rate Limiting** - Prevent brute force login attempts
4. **Audit Logging** - Log all login attempts and API access
5. **Token Blacklist** - Invalidate tokens on logout
6. **HTTPS Only** - Enable secure cookie transmission in production

---

**Implementation Date:** January 28, 2025  
**Status:** ✅ Complete and Tested  
**JWT Version:** jjwt 0.12.3  
**Spring Boot Version:** 3.5.8  
**Algorithm:** HS256 (HMAC with SHA-256)
