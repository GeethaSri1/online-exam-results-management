# Troubleshooting: Backend IntelliJ + Frontend VS Code

## Problem
Application works when both backend and frontend are in VS Code, but fails when backend is in IntelliJ and frontend in VS Code.

## Root Causes & Solutions

### 1. **Backend Port Configuration**
- **Issue**: Backend might not be running on port 8080 in IntelliJ
- **Check**:
  ```
  Backend should run on: http://localhost:8080
  Frontend Vite dev server: http://localhost:5173
  ```
- **Solution**:
  - In IntelliJ, open **Run → Edit Configurations**
  - Ensure the Spring Boot configuration has no custom port overrides
  - Verify in `application.properties` that `server.port` is NOT set (defaults to 8080)

### 2. **Dependencies Not Resolved in IntelliJ**
- **Issue**: Maven dependencies not properly loaded in IntelliJ
- **Solution**:
  - Open IntelliJ
  - Go to **File → Invalidate Caches and Restart**
  - Right-click on `pom.xml` → **Maven → Reload All Maven Projects**
  - Wait for indexing to complete

### 3. **MongoDB Connection Failure**
- **Issue**: MongoDB might not be running when you open IntelliJ
- **Check**: Run in terminal:
  ```bash
  sudo systemctl status mongodb
  # or
  docker ps | grep mongo
  ```
- **Solution**: Ensure MongoDB is running:
  ```bash
  # If using Docker
  docker-compose up -d
  
  # If using system MongoDB
  sudo systemctl start mongodb
  ```

### 4. **CORS Configuration**
- **Current**: Backend allows `http://localhost:5173` and `http://localhost:3000`
- **Vite Default**: Port 5173
- **Solution**: Verify Vite is running on 5173:
  ```bash
  cd online_exam_results_management
  npm run dev
  # Should output: VITE v7.2.4 ready in XXX ms → Local: http://localhost:5173/
  ```

### 5. **Backend Not Fully Starting in IntelliJ**
- **Check**: Look at IntelliJ's Run console for errors:
  - Look for: `"Application started in X seconds"`
  - Look for MongoDB connection messages
  - Look for any exceptions at startup
- **Solution**: 
  - Stop any existing backend process: `lsof -i :8080` and kill if needed
  - Run from IntelliJ with **Debug mode** enabled to see full startup logs

### 6. **Environment Variable or Build Issue**
- **Solution**: Build the project first:
  ```bash
  cd Online_Exam__Result_Management_System
  ./mvnw clean install -DskipTests
  ```
  Then run from IntelliJ

---

## Quick Diagnostic Checklist

- [ ] MongoDB is running and accessible
- [ ] Backend runs on port 8080
- [ ] Frontend Vite runs on port 5173
- [ ] Browser DevTools Network tab shows requests going to `http://localhost:8080`
- [ ] No CORS errors in browser console
- [ ] No errors in IntelliJ Run console
- [ ] Maven dependencies resolved in IntelliJ

---

## How to Verify Backend is Running

From terminal:
```bash
curl -X GET http://localhost:8080/swagger-ui.html
# Should return HTML if backend is running
```

Or check via API:
```bash
curl -X GET http://localhost:8080/api/students
# Should return JSON (may be 401 if no token, but means backend responds)
```

---

## IDE Configuration Recommendation

If issues persist, here's the recommended setup:
- **Backend**: IntelliJ IDEA (Spring Boot projects work best here)
- **Frontend**: VS Code (better Vite integration and debugging)
- **Database**: Docker container running in background
  ```bash
  docker-compose up -d
  ```

