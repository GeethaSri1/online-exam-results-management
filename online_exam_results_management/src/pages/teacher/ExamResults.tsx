import { useState, useEffect } from "react";
import { useParams, useNavigate } from "react-router-dom";
import { getExamResults } from "../../api/resultsApi";
import type { ExamResultsSummary } from "../../models/ExamResultsSummary";
import type { Exam } from "../../models/Exam";
import { getExamById } from "../../api/examApi";
import "../../styles/results.css";

/**
 * Component to display exam results for a teacher.
 * Shows list of all students with their scores and accuracy.
 * Sorted by accuracy (highest first).
 */
export default function ExamResults() {
  const { examId } = useParams<{ examId: string }>();
  const navigate = useNavigate();
  const [results, setResults] = useState<ExamResultsSummary[]>([]);
  const [exam, setExam] = useState<Exam | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    if (!examId) {
      setError("No exam selected");
      setLoading(false);
      return;
    }

    fetchResults();
  }, [examId]);

  const fetchResults = async () => {
    try {
      setLoading(true);
      setError("");

      // Fetch exam details
      try {
        const examRes = await getExamById(examId!);
        setExam(examRes.data);
      } catch (examErr: any) {
        console.error("Error fetching exam details:", examErr);
        // Don't fail completely if exam fetch fails
      }

      // Fetch results
      try {
        const resultsRes = await getExamResults(examId!);
        console.log("Results response:", resultsRes.data);
        setResults(resultsRes.data || []);

        if (!resultsRes.data || resultsRes.data.length === 0) {
          setError("No results found for this exam yet.");
        }
      } catch (resultsErr: any) {
        console.error("Error fetching results:", resultsErr);
        console.error("Error status:", resultsErr.response?.status);
        console.error("Error data:", resultsErr.response?.data);
        const errorMsg =
          resultsErr.response?.data?.message || 
          resultsErr.message || 
          "Failed to fetch exam results";
        setError(errorMsg);
      }
    } catch (err: any) {
      console.error("Unexpected error:", err);
      setError("An unexpected error occurred");
    } finally {
      setLoading(false);
    }
  };

  // Get the student with highest accuracy
  const topStudent = results.length > 0 ? results[0] : null;

  // Calculate average accuracy
  const averageAccuracy =
    results.length > 0
      ? (results.reduce((sum, r) => sum + r.accuracy, 0) / results.length).toFixed(2)
      : "0.00";

  return (
    <div className="results-container">
      <div className="results-header">
        <h2>Exam Results</h2>
        <button 
          className="back-btn" 
          onClick={() => navigate("/teacher/dashboard")}
          title="Go back to dashboard"
        >
          ← Back to Dashboard
        </button>
      </div>

      {exam && (
        <div className="exam-info">
          <h3>{exam.subjectName}</h3>
          <p>Date: {exam.dateOfExam}</p>
        </div>
      )}

      {loading && <p className="loading">Loading results...</p>}

      {error && <p className="error-text">{error}</p>}

      {!loading && results.length > 0 && (
        <>
          {/* Summary Section */}
          <div className="results-summary">
            <div className="summary-card">
              <h4>Total Attempts</h4>
              <p className="summary-value">{results.length}</p>
            </div>
            <div className="summary-card">
              <h4>Average Accuracy</h4>
              <p className="summary-value">{averageAccuracy}%</p>
            </div>
            {topStudent && (
              <div className="summary-card highlight">
                <h4>Highest Score</h4>
                <p className="summary-value">{topStudent.studentName}</p>
                <p className="summary-sub">{topStudent.accuracy}%</p>
              </div>
            )}
          </div>

          {/* Results Table */}
          <div className="results-table-wrapper">
            <table className="results-table">
              <thead>
                <tr>
                  <th>Rank</th>
                  <th>Student Name</th>
                  <th>Roll Number</th>
                  <th>Score</th>
                  <th>Total Questions</th>
                  <th>Accuracy (%)</th>
                  <th>Status</th>
                </tr>
              </thead>
              <tbody>
                {results.map((result, index) => (
                  <tr
                    key={index}
                    className={
                      index === 0 ? "top-rank" : result.passed ? "passed" : ""
                    }
                  >
                    <td className="rank-badge">
                      {index === 0 ? "🥇" : index === 1 ? "🥈" : index === 2 ? "🥉" : index + 1}
                    </td>
                    <td>{result.studentName}</td>
                    <td>{result.rollNumber}</td>
                    <td>
                      <strong>
                        {result.score}/{result.totalQuestions}
                      </strong>
                    </td>
                    <td>{result.totalQuestions}</td>
                    <td>
                      <div className="accuracy-bar">
                        <div
                          className="accuracy-fill"
                          style={{
                            width: `${result.accuracy}%`,
                            backgroundColor: getAccuracyColor(result.accuracy),
                          }}
                        >
                          <span className="accuracy-text">
                            {result.accuracy.toFixed(2)}%
                          </span>
                        </div>
                      </div>
                    </td>
                    <td>
                      <span className={`status-badge ${result.passed ? "passed" : "failed"}`}>
                        {result.passed ? "Passed" : "Failed"}
                      </span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          {/* Statistics */}
          <div className="results-stats">
            <p>
              <strong>Passed:</strong> {results.filter((r) => r.passed).length} /{" "}
              {results.length}
            </p>
            <p>
              <strong>Submitted:</strong> {results.filter((r) => r.submitted).length} /{" "}
              {results.length}
            </p>
          </div>
        </>
      )}

      {!loading && results.length === 0 && !error && (
        <p className="no-results">No students have attempted this exam yet.</p>
      )}
    </div>
  );
}

/**
 * Helper function to determine color based on accuracy
 */
function getAccuracyColor(accuracy: number): string {
  if (accuracy >= 80) return "#4CAF50"; // Green
  if (accuracy >= 60) return "#FFC107"; // Orange
  if (accuracy >= 40) return "#FF9800"; // Dark Orange
  return "#F44336"; // Red
}
