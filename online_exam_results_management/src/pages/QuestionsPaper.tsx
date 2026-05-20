import { useCallback, useEffect, useRef, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import { getQuestionsForAttempt } from "../api/questionApi";
import { submitAttempt } from "../api/attemptApi";
import type { Question } from "../models/Question";
import "../styles/question.css";


// Question paper component
// Handles question rendering, answer selection, timer, and submission

export default function QuestionsPaper() {
  const { attemptId } = useParams<{ attemptId: string }>();
  const navigate = useNavigate();

  // State to store questions fetched from backend
  const [questions, setQuestions] = useState<Question[]>([]);
  // Index of the currently displayed question
  const [current, setCurrent] = useState(0);
  // Stores selected answers for each question (indexed)
  const [answers, setAnswers] = useState<string[]>([]);
  // Remaining exam time in seconds (10 minutes)
  const [timeLeft, setTimeLeft] = useState(10 * 60);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
// Ref to prevent multiple submissions (manual + auto-submit)
  const submittedRef = useRef(false);
  
  /**
   * Handles exam submission
   * - Prevents duplicate submission
   * - Sends answers to backend
   * - Navigates to result page with score
   */
  const handleSubmit = useCallback(async () => {
    if (submittedRef.current) return;
    submittedRef.current = true;
    console.log("Submitting answers:", answers);
    const res = await submitAttempt(attemptId!, answers);
    // Navigate to result page with computed score
    navigate(`/result/${attemptId}`, {
      state: {
        score: res.data.score,
        totalQuestions: questions.length,
        attemptId
      }
    });
  }, [answers, attemptId, navigate, questions.length]);

 /**
   * Fetch questions for the current exam attempt
   * Initializes answers array based on question count
   */
  useEffect(() => {
    if (!attemptId) return;

    getQuestionsForAttempt(attemptId)
      .then(res => {
        setQuestions(res.data);
        setAnswers(new Array(res.data.length).fill(""));
        setError("");
      })
      .catch(err => {
        console.error("Error loading questions:", err);
        setError("Failed to load questions. Please try again.");
      })
      .finally(() => setLoading(false));
  }, [attemptId]);

 
 /**
   * Countdown timer logic
   * - Decrements time every second
   * - Auto-submits exam when time reaches zero
   */
  useEffect(() => {
    if (timeLeft <= 0) {
      handleSubmit();
      return;
    }

    const timer = setInterval(() => {
      setTimeLeft(t => t - 1);
    }, 1000);

    return () => clearInterval(timer);
  }, [timeLeft, handleSubmit]);

  

  const selectAnswer = (option: string) => {
    setAnswers(prev => {
      const updated = [...prev];
      updated[current] = option;
      return updated;
    });
  };

  if (loading) return <p className="center">Loading questions...</p>;
  if (error) return <p className="center" style={{ color: "red" }}>{error}</p>;
  if (!questions.length) return <p className="center">No questions found</p>;

  const q = questions[current];
  // Convert remaining time to minutes and seconds
  const minutes = Math.floor(timeLeft / 60);
  const seconds = timeLeft % 60;

  return (
    <div className="qp-container">
      <div className="timer">
        Time Left: {minutes}:{seconds.toString().padStart(2, "0")}
      </div>

      <h3>
        Question {current + 1} of {questions.length}
      </h3>

      <p className="qp-question">{q.questionText}</p>

      {["A", "B", "C", "D"].map(opt => {
        const value = q[`option${opt}` as keyof Question] as string;
        return (
          <label key={opt} className="qp-option">
            <input
              type="radio"
              checked={answers[current] === opt}
              onChange={() => selectAnswer(opt)}
            />
            {opt}. {value}
          </label>
        );
      })}

      <div className="qp-nav">
        <button disabled={current === 0} onClick={() => setCurrent(c => c - 1)}>
          Previous
        </button>

        {current === questions.length - 1 ? (
          <button className="submit-btn" onClick={handleSubmit}>
            Submit Exam
          </button>
        ) : (
          <button onClick={() => setCurrent(c => c + 1)}>Next</button>
        )}
      </div>
    </div>
  );
}
