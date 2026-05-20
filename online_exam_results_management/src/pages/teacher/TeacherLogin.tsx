import { useState } from "react";
import { teacherLogin } from "../../api/teacherApi";
import { useNavigate } from "react-router-dom";
import "../../styles/teacher.css";

// Teacher login page component
// Authenticates with JWT and stores token in localStorage
export default function TeacherLogin() {

  // State to store teacher ID input value
  const [teacherId, setTeacherId] = useState("");
  // State to store password input value
  const [password, setPassword] = useState("");
  // State to track loading
  const [loading, setLoading] = useState(false);
  // State to store error message
  const [error, setError] = useState("");
  // Hook to programmatically navigate between routes
  const navigate = useNavigate();

  /**
   * Handles teacher login submission
   * - Calls backend login API to get JWT token
   * - Stores token and teacher info in localStorage
   * - Redirects to teacher exam creation page
   */
  const submit = async () => {
    try {
      setError("");
      setLoading(true);

      console.log("Attempting teacher login with:", { teacherId }); // Debug

      // Call login endpoint
      const res = await teacherLogin(teacherId, password);
      
      console.log("Full response:", res); // Debug full response
      const { token, userId, role, name } = res.data;

      console.log("Teacher Login Response:", { token, userId, role, name }); // Debug

      if (!token) {
        setError("No token received from server");
        return;
      }

      if (!role) {
        setError("No role received from server");
        console.error("Response data:", res.data);
        return;
      }

      // Store JWT token in localStorage
      localStorage.setItem("token", token);
      // Store teacher info for reference
      localStorage.setItem("userId", userId);
      localStorage.setItem("role", role);
      localStorage.setItem("userName", name);
      localStorage.setItem("teacher", JSON.stringify({ id: userId, name, role }));

      console.log("Stored role:", localStorage.getItem("role")); // Debug
      console.log("All localStorage:", {
        token: localStorage.getItem("token") ? "set" : "not set",
        userId: localStorage.getItem("userId"),
        role: localStorage.getItem("role"),
        userName: localStorage.getItem("userName")
      });

      // Navigate to teacher dashboard page after successful login
      console.log("Navigating to /teacher/dashboard");
      navigate("/teacher/dashboard");
    } catch (err: any) {
      const errorMessage = err.response?.data?.message || err.message || "Login failed. Please check your credentials.";
      console.error("Full login error:", err);
      console.error("Error response:", err.response);
      setError(errorMessage);
    } finally {
      setLoading(false);
    }
  };

  const handleKeyPress = (e: React.KeyboardEvent) => {
    if (e.key === "Enter") {
      submit();
    }
  };

  return (
    <div className="teacher-login">
      <h2>Teacher Login</h2>
      
      {error && <p style={{ color: "red" }}>{error}</p>}

      <input
        placeholder="Teacher ID"
        value={teacherId}
        onChange={e => setTeacherId(e.target.value)}
        onKeyPress={handleKeyPress}
      />

      <input
        type="password"
        placeholder="Password"
        value={password}
        onChange={e => setPassword(e.target.value)}
        onKeyPress={handleKeyPress}
      />

      <button
        className="teacher-btn"
        onClick={submit}
        disabled={loading}
      >
        {loading ? "Logging in..." : "Login"}
      </button>
    </div>
  );
}
