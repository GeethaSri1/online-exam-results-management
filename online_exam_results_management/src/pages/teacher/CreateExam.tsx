import { useState , useEffect} from "react";
import { createExam , getAllExams} from "../../api/examApi";
import { useNavigate } from "react-router-dom";
import type{ Exam } from "../../models/Exam";
import "../../styles/teacher.css";

// Page to allow teachers to create a new exam
// Validates teacher session and redirects to question creation
export default function CreateExam() {

  // Retrieve logged-in teacher details from localStorage
  const teacher = JSON.parse(localStorage.getItem("teacher") || "null");
  // Hook used for programmatic navigation after exam creation
  const navigate = useNavigate();

  // State to store exam subject name
  const [subjectName, setSubjectName] = useState("");
  // State to store exam date
  const [dateOfExam, setDate] = useState("");
  // State to store existing exams (for potential validation)
  const [existingExams, setExistingExams] = useState<Exam[]>([]);

  // If teacher session is missing, block access to this page
  if (!teacher) {
    return <p className="error-text">Session expired. Please login again.</p>;
  }

  //Fetch all exams when page loads
  useEffect(() => {
    fetchExistingExams();
  }, []);
  const fetchExistingExams = async () => {
    try {
      const res = await getAllExams();
      setExistingExams(res.data);
    } catch (error) {
      console.error("Failed to fetch exams", error);
    }
  };
  
  /**
   * Handles exam creation
   * - Sends exam details to backend
   * - Stores generated examId in localStorage
   * - Redirects teacher to add questions page
   */
  const submit = async () => {
    const res = await createExam({ subjectName,dateOfExam,isActive: true });

    // Store examId for linking questions to this exam
    localStorage.setItem("examId", res.data.id);
    // Navigate to question creation page
    navigate("/teacher/add-questions");
  };

  return (
    <div className="teacher-page">

    
      {existingExams.length > 0 && (
        <div className="existing-exams">
          <h3>Existing Exams</h3>

          <table>
            <thead>
              <tr>
                <th>Subject</th>
                <th>Date</th>
              
              </tr>
            </thead>
            <tbody>
              {existingExams.map((exam) => (
                <tr key={exam.id}>
                  <td>{exam.subjectName}</td>
                  <td>{exam.dateOfExam}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
      <h2>Create Exam</h2>

      <input
        placeholder="Subject Name"
        onChange={e => setSubjectName(e.target.value)}
      />

      <input
        type="date"
        onChange={e => setDate(e.target.value)}
      />

      <button className="teacher-btn" onClick={submit}>
        Create Exam
      </button>
    </div>
  );
}
