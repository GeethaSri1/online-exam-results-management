import { useState, useEffect } from "react";
import { getQuestionsByExam, deleteQuestion } from "../../api/questionApi";
import { useNavigate } from "react-router-dom";
import "../../styles/teacher.css";

/**
 * Question type for display
 */
type QuestionData = {
  id: string;
  questionText: string;
  optionA: string;
  optionB: string;
  optionC: string;
  optionD: string;
  correctAnswer: string;
};

/**
 * Manage Questions Component
 * Allows teachers to view and delete questions for an exam
 */
export default function ManageQuestions() {
  const examId = localStorage.getItem("examId");
  const navigate = useNavigate();

  const [questions, setQuestions] = useState<QuestionData[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [deletingId, setDeletingId] = useState<string | null>(null);

  /**
   * Fetch questions for the exam on component mount
   */
  useEffect(() => {
    if (examId) {
      fetchQuestions();
    } else {
      setLoading(false);
      setError("No exam selected");
    }
  }, [examId]);

  const fetchQuestions = async () => {
    try {
      setLoading(true);
      setError("");
      const res = await getQuestionsByExam(examId);
      console.log("Questions loaded:", res.data);
      setQuestions(res.data || []);
    } catch (err: any) {
      console.error("Failed to fetch questions:", err);
      const errorMsg = 
        err.response?.data?.message || 
        err.message || 
        "Failed to load questions";
      setError(errorMsg);
      setQuestions([]);
    } finally {
      setLoading(false);
    }
  };

  /**
   * Delete a specific question
   */
  const handleDeleteQuestion = async (questionId: string) => {
    if (!window.confirm("Are you sure you want to delete this question?")) {
      return;
    }

    try {
      setDeletingId(questionId);
      await deleteQuestion(questionId);
      
      // Remove from local state
      setQuestions(questions.filter(q => q.id !== questionId));
      setError("");
    } catch (err: any) {
      console.error("Failed to delete question:", err);
      const errorMsg = 
        err.response?.data?.message || 
        "Failed to delete question";
      setError(errorMsg);
    } finally {
      setDeletingId(null);
    }
  };

  const handleGoBack = () => {
    localStorage.removeItem("examId");
    navigate("/teacher/dashboard");
  };

  return (
    <div className="teacher-page">
      <div className="page-header">
        <h2>Manage Questions</h2>
        <button className="back-btn" onClick={handleGoBack}>
          ← Back to Dashboard
        </button>
      </div>

      {error && <p style={{ color: "red", marginBottom: "15px" }}>{error}</p>}

      {loading ? (
        <p>Loading questions...</p>
      ) : questions.length > 0 ? (
        <div className="questions-list">
          <p style={{ color: "#666", marginBottom: "15px" }}>
            Total Questions: <strong>{questions.length}</strong>
          </p>
          
          {questions.map((question, index) => (
            <div key={question.id} className="question-display-card">
              <div className="question-display-header">
                <h4>Question {index + 1}</h4>
                <button
                  className="delete-btn-sm"
                  onClick={() => handleDeleteQuestion(question.id)}
                  disabled={deletingId === question.id}
                  title="Delete this question"
                >
                  {deletingId === question.id ? "Deleting..." : "Delete"}
                </button>
              </div>

              <div className="question-display-content">
                <p className="question-text">
                  <strong>Q:</strong> {question.questionText}
                </p>

                <div className="options-grid">
                  <div className="option">
                    <span className="option-label">A.</span>
                    <span>{question.optionA}</span>
                  </div>
                  <div className="option">
                    <span className="option-label">B.</span>
                    <span>{question.optionB}</span>
                  </div>
                  <div className="option">
                    <span className="option-label">C.</span>
                    <span>{question.optionC}</span>
                  </div>
                  <div className="option">
                    <span className="option-label">D.</span>
                    <span>{question.optionD}</span>
                  </div>
                </div>

                <p className="correct-answer">
                  <strong>Correct Answer:</strong> 
                  <span className="answer-badge">{question.correctAnswer}</span>
                </p>
              </div>
            </div>
          ))}
        </div>
      ) : (
        <p style={{ textAlign: "center", color: "#888" }}>
          No questions found for this exam.
        </p>
      )}

      <div className="form-actions">
        <button 
          className="teacher-btn secondary" 
          onClick={handleGoBack}
        >
          Back to Dashboard
        </button>
      </div>
    </div>
  );
}
