import { NavLink, useNavigate, useLocation } from "react-router-dom";
import { useState, useEffect } from "react";
import "../styles/navbar.css";

// Navigation bar component
// Displays different links based on JWT token and user role
export default function Navbar() {

  // Hook to navigate programmatically (used during logout)
  const navigate = useNavigate();

  // State for user info
  const [userName, setUserName] = useState("");
  const [userRole, setUserRole] = useState("");

  // Re-read localStorage whenever the route changes so navbar updates
  // immediately after login/navigation without requiring a full page reload.
  const location = useLocation();
  useEffect(() => {
    const token = localStorage.getItem("token");
    const role = localStorage.getItem("role");
    const name = localStorage.getItem("userName");

    if (token && role && name) {
      setUserRole(role);
      setUserName(name);
    } else {
      setUserRole("");
      setUserName("");
    }
  }, [location]);

  // Check login status using JWT token
  const isLoggedIn = !!localStorage.getItem("token");
  const isStudent = userRole === "STUDENT";
  const isTeacher = userRole === "TEACHER";

  /**
   * Handles logout for both students and teachers
   * - Clears JWT token and user data from localStorage
   * - Redirects user to login page
   */
  const logout = () => {
    localStorage.removeItem("token");
    localStorage.removeItem("userId");
    localStorage.removeItem("role");
    localStorage.removeItem("userName");

    // Reset state
    setUserName("");
    setUserRole("");

    navigate("/login");
  };

  return (
    <nav className="navbar">
      <div className="nav-left">
        <h3 className="logo"> Online Exam Portal </h3>
      </div>

      <div className="nav-right">
        <NavLink to="/" className="nav-link">
          Home
        </NavLink>

        {!isLoggedIn && (
          <>
            <NavLink to="/register" className="nav-link">
              Register
            </NavLink>

            <NavLink to="/login" className="nav-link">
              Student Login
            </NavLink>

            <NavLink to="/teacher/login" className="nav-link">
              Teacher Login
            </NavLink>
          </>
        )}

        {isStudent && (
          <NavLink to="/exams" className="nav-link">
            Exams
          </NavLink>
        )}

        {isTeacher && (
          <NavLink to="/teacher/dashboard" className="nav-link">
            Dashboard
          </NavLink>
        )}

        {isLoggedIn && (
          <>
            <div className="user-greeting">
              Welcome, <strong>{userName}</strong> 
              <span className="user-badge">{userRole}</span>
            </div>
            <button className="logout-btn" onClick={logout}>
              Logout
            </button>
          </>
        )}
      </div>
    </nav>
  );
}
