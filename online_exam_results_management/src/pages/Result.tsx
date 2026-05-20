import { useEffect, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import { getAttemptResult } from "../api/attemptApi";

export default function Result() {
  const { attemptId } = useParams<{ attemptId: string }>();
  const navigate = useNavigate();

  const [score, setScore] = useState<number | null>(null);
  const [total, setTotal] = useState<number | null>(null);

  useEffect(() => {
    if (!attemptId) return;

    getAttemptResult(attemptId).then(res => {
      setScore(res.data.score);
      setTotal(res.data.totalQuestions);
    });
  }, [attemptId]);

  if (score === null || total === null) {
    return <p style={{ textAlign: "center" }}>Loading result...</p>;
  }

  const accuracy = ((score / total) * 100).toFixed(2);

  return (
    <div style={{ textAlign: "center", padding: 40 }}>
      <h2>Exam Result</h2>

      <p>Total Questions: {total}</p>
      <p>Correct Answers: {score}</p>
      <p>Accuracy: {accuracy}%</p>

      <button onClick={() => navigate(`/review/${attemptId}`)}>
        Review Answers
      </button>
    </div>
  );
}
