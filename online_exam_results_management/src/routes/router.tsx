// src/router/router.ts
import { createBrowserRouter } from "react-router-dom";
import App from "../App";
import PrivateRoute from "../components/PrivateRoute";

// Student pages
import Home from "../pages/Home";
import Register from "../pages/Register";
import Login from "../pages/Login";
import Exams from "../pages/Exams";
import Instructions from "../pages/Instructions";
import Attempt from "../pages/Attempt";
import Result from "../pages/Result";
import Review from "../pages/Review";
import ErrorPage from "../pages/ErrorPage";

// Teacher pages
import TeacherLogin from "../pages/teacher/TeacherLogin";
import TeacherDashboard from "../pages/teacher/TeacherDashboard";
import AddQuestions from "../pages/teacher/AddQuestions";
import ManageQuestions from "../pages/teacher/ManageQuestions";
import ExamResults from "../pages/teacher/ExamResults"; // ✅ USE EXISTING FILE

export const router = createBrowserRouter([
  {
    path: "/",
    element: <App />,
    errorElement: <ErrorPage />,
    children: [
      { index: true, element: <Home /> },

      // Public
      { path: "login", element: <Login /> },
      { path: "register", element: <Register /> },

      // Student
      {
        path: "exams",
        element: (
          <PrivateRoute requiredRole="STUDENT">
            <Exams />
          </PrivateRoute>
        )
      },
      {
        path: "instructions/:attemptId",
        element: (
          <PrivateRoute requiredRole="STUDENT">
            <Instructions />
          </PrivateRoute>
        )
      },
      {
        path: "attempt/:attemptId",
        element: (
          <PrivateRoute requiredRole="STUDENT">
            <Attempt />
          </PrivateRoute>
        )
      },
      {
        path: "result/:attemptId",
        element: (
          <PrivateRoute requiredRole="STUDENT">
            <Result />
          </PrivateRoute>
        )
      },
      {
        path: "review/:attemptId",
        element: (
          <PrivateRoute requiredRole="STUDENT">
            <Review />
          </PrivateRoute>
        )
      },

      // Teacher
      { path: "teacher/login", element: <TeacherLogin /> },

      {
        path: "teacher/dashboard",
        element: (
          <PrivateRoute requiredRole="TEACHER">
            <TeacherDashboard />
          </PrivateRoute>
        )
      },
      {
        path: "teacher/add-questions",
        element: (
          <PrivateRoute requiredRole="TEACHER">
            <AddQuestions />
          </PrivateRoute>
        )
      },
      {
        path: "teacher/manage-questions",
        element: (
          <PrivateRoute requiredRole="TEACHER">
            <ManageQuestions />
          </PrivateRoute>
        )
      },

      // ✅ TEACHER RESULTS (EXAM-BASED)
      {
        path: "teacher/results/:examId",
        element: (
          <PrivateRoute requiredRole="TEACHER">
            <ExamResults />
          </PrivateRoute>
        )
      }
    ]
  }
]);
