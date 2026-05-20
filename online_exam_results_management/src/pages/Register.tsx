import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { addStudent } from "../api/studentApi";
import "../styles/form.css";

// Student registration page
// Collects student details and registers them in the system
export default function Register() {
  const navigate = useNavigate();

  // State to manage registration form data
  const [form, setForm] = useState({
    rollNumber: "",
    studentName: "",
    email: "",
    yearOfStudy: "",
    isActive: true
  });

  /**
   * Handles form submission
   * - Sends registration data to backend
   * - Redirects user to login page on success
   */
  const submit = async () => {
    try {
      await addStudent(form);
      alert("Registration successful");
      // Navigate to login page after successful registration
      navigate("/login");  
    } catch {
      alert("Registration failed");
    }
  };

  return (
    <div className="card">
      <h2>Register</h2>

      <input placeholder="Roll Number"
        onChange={e => setForm({ ...form, rollNumber: e.target.value })} />

      <input placeholder="Student Name"
        onChange={e => setForm({ ...form, studentName: e.target.value })} />

      <input placeholder="Email"
        onChange={e => setForm({ ...form, email: e.target.value })} />

      <input placeholder="Year of Study | passed Out Year"
        onChange={e => setForm({ ...form, yearOfStudy: e.target.value })} />

      <button onClick={submit}>Register</button>
    </div>
  );
}
