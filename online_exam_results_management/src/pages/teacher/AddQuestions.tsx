import { useState } from "react";
import { addQuestions } from "../../api/questionApi";
import { useNavigate } from "react-router-dom";
import "../../styles/teacher.css";

/**
 * Question type definition
 * Represents the structure of a single exam question
 */
type Question = {
  questionText: string;
  optionA: string;
  optionB: string;
  optionC: string;
  optionD: string;
  correctAnswer: string;
};

// Page to allow teachers to add multiple questions to an exam
export default function AddQuestions() {
  // Retrieve teacher ID and current exam ID from localStorage
  const teacherId = localStorage.getItem("userId");
  const examId = localStorage.getItem("examId");
  const navigate = useNavigate();

  // State to manage dynamic list of questions
  const [questions, setQuestions] = useState<Question[]>([
    {
      questionText: "",
      optionA: "",
      optionB: "",
      optionC: "",
      optionD: "",
      correctAnswer: ""
    }
  ]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  // Whether all questions are still empty (teacher hasn't added any)
  const allEmpty = questions.every(q =>
    !q.questionText && !q.optionA && !q.optionB && !q.optionC && !q.optionD && !q.correctAnswer
  );

  /**
   * Deletes a specific question from the list
   * @param i - Index of the question to delete
   */
  const deleteQuestion = (i: number) => {
    if (questions.length === 1) {
      setError("At least one question is required");
      return;
    }
    const updatedQuestions = questions.filter((_, index) => index !== i);
    setQuestions(updatedQuestions);
    setError("");
  };

   /**
   * Updates a specific field of a specific question
   * @param i - Index of the question in the list
   * @param field - Field name to update
   * @param value - New value for the field
   */
  const update = (i: number, field: keyof Question, value: string) => {
    const copy = [...questions];
    copy[i][field] = value;
    setQuestions(copy);
  };

  /**
   * Adds a new empty question to the list
   */
  const addMore = () => {
    setQuestions([...questions, {
      questionText: "",
      optionA: "",
      optionB: "",
      optionC: "",
      optionD: "",
      correctAnswer: ""
    }]);
  };

   /**
   * Submits all questions to the backend for the current exam
   */
  const submit = async () => {
    try {
      // Validate that all questions are filled
      const allFilled = questions.every(q => 
        q.questionText && q.optionA && q.optionB && q.optionC && q.optionD && q.correctAnswer
      );

      if (!allFilled) {
        setError("Please fill in all fields for all questions");
        return;
      }

      setLoading(true);
      setError("");
      await addQuestions(teacherId, examId, questions);
      
      // Clear the stored exam ID and reset form
      localStorage.removeItem("examId");
      
      alert("Questions saved successfully!");
      // Navigate back to teacher dashboard
      navigate("/teacher/dashboard");
    } catch (err: any) {
      console.error("Error saving questions:", err);
      setError(err.response?.data?.message || "Failed to save questions");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="teacher-page">
      <h2>Add Questions for Exam</h2>

      {!teacherId && (
        <p className="error-text">Session expired. Please login again.</p>
      )}

      {!examId && (
        <p className="error-text">No exam selected. Please create or select an exam first.</p>
      )}

      {error && <p style={{ color: "red" }}>{error}</p>}

      {questions.map((q, i) => (
        <div key={i} className="question-card">
          <div className="question-header">
            <h4>Question {i + 1}</h4>
            {questions.length > 1 && (
              <button 
                type="button"
                className="delete-btn"
                onClick={() => deleteQuestion(i)}
                title="Delete this question"
              >
                × Delete
              </button>
            )}
          </div>

          <input 
            placeholder="Question" 
            value={q.questionText}
            onChange={e => update(i, "questionText", e.target.value)} 
          />
          <input 
            placeholder="Option A" 
            value={q.optionA}
            onChange={e => update(i, "optionA", e.target.value)} 
          />
          <input 
            placeholder="Option B" 
            value={q.optionB}
            onChange={e => update(i, "optionB", e.target.value)} 
          />
          <input 
            placeholder="Option C" 
            value={q.optionC}
            onChange={e => update(i, "optionC", e.target.value)} 
          />
          <input 
            placeholder="Option D" 
            value={q.optionD}
            onChange={e => update(i, "optionD", e.target.value)} 
          />
          <input 
            placeholder="Correct Answer (A/B/C/D)" 
            value={q.correctAnswer}
            onChange={e => update(i, "correctAnswer", e.target.value)} 
          />
        </div>
      ))}

      {teacherId && examId && (
        <div className="actions">
          <button 
            className="teacher-btn" 
            onClick={addMore}
            disabled={loading}
          >
            Add More
          </button>
          <button 
            className="teacher-btn secondary" 
            onClick={submit}
            disabled={loading}
          >
            {loading ? "Saving..." : "Save Questions"}
          </button>
          {allEmpty && (
            <button
              className="teacher-btn secondary"
              onClick={() => navigate("/teacher/dashboard")}
              disabled={loading}
              style={{ marginLeft: 8 }}
            >
              Back to Dashboard
            </button>
          )}
        </div>
      )}
    </div>
  );
}