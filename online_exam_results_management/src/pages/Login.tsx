import { useState } from "react";
import { useNavigate } from "react-router-dom";
import axios from "axios";
import "../styles/form.css";

// Student login page
// Authenticates with JWT and stores token in localStorage
export default function Login() {

  // Hook to navigate programmatically after successful login
  const navigate = useNavigate();

  // State to store roll number input
  const [rollNumber, setRollNumber] = useState("");
  // State to store email input
  const [email, setEmail] = useState("");
  // State to track loading
  const [loading, setLoading] = useState(false);
  // State to store error message
  const [error, setError] = useState("");

  /**
   * Handles student login with JWT
   * - Sends credentials to backend login endpoint
   * - Stores JWT token and user info in localStorage
   * - Redirects to exams page on success
   */
  const login = async () => {
    try {
      setError("");
      setLoading(true);

      // Call login endpoint with credentials
      const res = await axios.post("http://localhost:8080/students/login", {
        userId: rollNumber,
        password: email  // Using email as password for login validation
      });

      // Extract token and user info from response
      const { token, userId, role, name } = res.data;

      // Store JWT token in localStorage
      localStorage.setItem("token", token);
      // Store user info for reference
      localStorage.setItem("userId", userId);
      localStorage.setItem("role", role);
      localStorage.setItem("userName", name);
      localStorage.setItem("rollNumber", userId); // Store roll number for exam API calls

      // Redirect to exams page
      navigate("/exams");
    } catch (err: any) {
      setError(err.response?.data?.message || "Login failed. Please check your credentials.");
      console.error("Login error:", err);
    } finally {
      setLoading(false);
    }
  };

  const handleKeyPress = (e: React.KeyboardEvent) => {
    if (e.key === "Enter") {
      login();
    }
  };

  return (
    <div className="card">
      <h2>Student Login</h2>

      {error && <p style={{ color: "red" }}>{error}</p>}

      <input
        placeholder="Roll Number"
        value={rollNumber}
        onChange={e => setRollNumber(e.target.value)}
        onKeyPress={handleKeyPress}
      />

      <input
        placeholder="Email"
        type="email"
        value={email}
        onChange={e => setEmail(e.target.value)}
        onKeyPress={handleKeyPress}
      />

      <button onClick={login} disabled={loading}>
        {loading ? "Logging in..." : "Login"}
      </button>
    </div>
  );
}
