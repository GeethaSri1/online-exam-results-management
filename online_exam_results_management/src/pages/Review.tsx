import { useEffect, useState } from "react";
import { useParams } from "react-router-dom";
import { getReview } from "../api/attemptApi";
import "../styles/review.css";

interface Review {
  questionText: string;
  optionA: string;
  optionB: string;
  optionC: string;
  optionD: string;
  correctAnswer: string;
  selectedAnswer: string | null;
}

export default function Review() {
  const { attemptId } = useParams<{ attemptId: string }>();
  const [data, setData] = useState<Review[]>([]);

  useEffect(() => {
    if (!attemptId) return;
    getReview(attemptId).then(res => setData(res.data));
  }, [attemptId]);

  return (
    <div className="review-page">
      <h2>Answer Review</h2>

      {data.map((q, i) => {
        const notAttempted = !q.selectedAnswer;

        return (
          <div key={i} className={`review-card ${notAttempted ? "not-attempted" : ""}`}>
            <p>{i + 1}. {q.questionText}</p>

            {notAttempted && (
              <p className="not-attempted-text">
                ⚠ Not attempted
              </p>
            )}

            {(["A", "B", "C", "D"] as const).map(opt => {
  const text = q[`option${opt}`];
  const isCorrect = opt === q.correctAnswer;
  const isSelected = opt === q.selectedAnswer;

  let className = "option";

  if (notAttempted) {
    
    if (isCorrect) className += " correct-answer";
  } else {
    
    // Normal attempted logic
    if (isCorrect) className += " correct";
    else if (isSelected) className += " wrong";
  }

  return (
    <div key={opt} className={className}>
      {opt}. {text}
    </div>
  );
})}
    </div>
  );
      })}
    </div>
  );
}
