# Teacher Login Testing Guide

## Prerequisites
- Backend running on http://localhost:8080
- Frontend running on http://localhost:5173
- MongoDB running (for data)

## Test Steps

### Step 1: Register a Teacher (if not already done)
1. Visit http://localhost:5173/
2. Click "Home" or register endpoint directly
3. Register teacher with:
   - Teacher ID: `T001`
   - Name: `Mr. Teacher`
   - Password: `password123`
   - Active: `true`

### Step 2: Login as Teacher
1. Visit http://localhost:5173/teacher/login
2. Enter credentials:
   - Teacher ID: `T001`
   - Password: `password123`
3. Click "Login" button

### Expected Behavior
- **Console Output Should Show:**
  ```
  Attempting teacher login with: { teacherId: "T001" }
  Full response: { data: { token: "...", userId: "T001", role: "TEACHER", name: "Mr. Teacher" } }
  Teacher Login Response: { token: "...", userId: "T001", role: "TEACHER", name: "Mr. Teacher" }
  Stored role: TEACHER
  All localStorage: { token: "set", userId: "T001", role: "TEACHER", userName: "Mr. Teacher" }
  Navigating to /teacher/dashboard
  ```

- **Page Should Navigate To:**
  - http://localhost:5173/teacher/dashboard

### Step 3: Teacher Dashboard Features
Once logged in as teacher, you should see:
1. **Create Exam Section** - Button to create new exam
   - Input: Subject Name (e.g., "Mathematics")
   - Input: Date (date picker)
   - Buttons: Create Exam, Cancel

2. **All Exams List** - Table showing:
   - Subject Name
   - Date
   - Status (Active/Inactive)
   - Action: "Add Questions" button for each exam

### Step 4: Create an Exam
1. Click "+ Create New Exam" button
2. Fill in:
   - Subject Name: `Physics 101`
   - Date: Select any future date
3. Click "Create Exam" button

**Expected:**
- Form closes
- Exam appears in the list
- Page shows success (or navigates to add questions)

### Step 5: Add Questions to Exam
1. Find your created exam in the list
2. Click "Add Questions" button for that exam
3. You should navigate to: http://localhost:5173/teacher/add-questions

### Step 6: Logout
Click "Logout" button in navbar to test logout flow

---

## Troubleshooting

### If login fails:
1. Check browser console (F12 → Console tab)
2. Look for error messages
3. Verify teacher credentials exist in MongoDB
4. Check backend console for errors

### If page redirects to student login:
1. Open browser console
2. Check localStorage: `localStorage.getItem("role")` should return `"TEACHER"`
3. If empty or undefined, login failed silently
4. Check error messages in console

### If exams don't load:
1. Check backend is running on port 8080
2. Verify JWT token is valid
3. Check browser console for error details
4. May be 401 error - refresh and login again

---

## Student Login (for comparison)
Student flow should still work:
1. Visit http://localhost:5173/login
2. Roll Number: `21MH1A0463` (or registered student)
3. Email: (registered email)
4. Should see: Exams page (with exams created by teachers)

---

## Database Test Data

### To create test data in MongoDB:

**Teacher:**
```json
{
  "teacherId": "T001",
  "name": "Mr. Teacher",
  "password": "password123",
  "active": true
}
```

**Student:**
```json
{
  "rollNumber": "21MH1A0463",
  "studentName": "Test Student",
  "email": "student@example.com",
  "password": "password123",
  "active": true
}
```

---

## Expected Routes After Login

### Student Routes (after `/login`):
- `/` - Home
- `/exams` - List of exams
- `/instructions/:attemptId` - Exam instructions
- `/attempt/:attemptId` - Take exam
- `/result/:attemptId` - View result

### Teacher Routes (after `/teacher/login`):
- `/` - Home
- `/teacher/dashboard` - Manage exams
- `/teacher/add-questions` - Add questions to exam
