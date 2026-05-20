import { useEffect, useState } from "react";
import { getExamsPaged, startExam } from "../api/examApi";
import { useNavigate } from "react-router-dom";
import "../styles/exams.css";


/**
 * Type definition for Exam object
 * Represents minimal data required for exam listing
 */
type Exam = {
  id: string;
  subjectName: string;
};

// Exams listing page for students
// Allows searching, pagination, and starting an exam
export default function Exams() {

  // State to store paginated list of exams
  const [exams, setExams] = useState<Exam[]>([]);

  // Stores exam IDs that are already completed by the student
  const [completed, setCompleted] = useState<string[]>([]);

  // Search keyword for filtering exams
  const [search, setSearch] = useState("");
  
  // Current page index (zero-based)
  const [page, setPage] = useState(0);

  // Total number of pages available
  const [totalPages, setTotalPages] = useState(0);

  // Retrieve logged-in student roll number from localStorage
  const rollNumber = localStorage.getItem("rollNumber");

  // Hook for programmatic navigation
  const navigate = useNavigate();

  /**
   * Load exams whenever:
   * - search term changes
   * - page number changes
   * - roll number changes (login/logout)
   */
  useEffect(() => {
    if (!rollNumber) return;
    loadExams();
  }, [search, page, rollNumber]);

  /**
   * Fetch paginated exams from backend
   */
  const loadExams = async () => {
    const res = await getExamsPaged(search, page, 5);
    setExams(res.data.content || []);
    setTotalPages(res.data.totalPages || 0);
  };



  /**
   * Starts an exam for the logged-in student
   * - Creates an exam attempt
   * - Navigates to instructions page
   * - Marks exam as completed if already attempted
   */
  const start = async (examId: string) => {
    try {
      const res = await startExam(rollNumber!, examId);
      navigate(`/instructions/${res.data.id}`);
    } catch (err: any) {
      // If exam already attempted, mark as completed
      setCompleted(prev =>
        prev.includes(examId) ? prev : [...prev, examId]
      );
    }
  };

  if (!rollNumber) {
    return <p className="center-text">Please login to continue</p>;
  }

  return (
    <div className="exams-page">
      <h2 className="exams-title">Available Exams</h2>

      <input
        className="search-input"
        placeholder="Search exam..."
        value={search}
        onChange={e => {
          setSearch(e.target.value);
          setPage(0);
        }}
      />

      
      {exams.map(exam => (
        <div key={exam.id} className="exam-card">
          <span className="exam-name">{exam.subjectName}</span>

          {completed.includes(exam.id) ? (
            <span className="completed-label">Completed</span>
          ) : (
            <button
              className="start-btn"
              onClick={() => start(exam.id)}
            >
              Start Exam
            </button>
          )}
        </div>
      ))}

      
      <div className="pagination">
        <button
          disabled={page === 0}
          onClick={() => setPage(p => p - 1)}
        >
          Prev
        </button>

        <span>
          Page {page + 1} of {totalPages}
        </span>

        <button
          disabled={page === totalPages - 1}
          onClick={() => setPage(p => p + 1)}
        >
          Next
        </button>
      </div>
    </div>
  );
}
