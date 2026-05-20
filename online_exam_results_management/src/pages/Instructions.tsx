import { useNavigate, useParams } from "react-router-dom";
import "../styles/instructions.css";

export default function Instructions() {
  const navigate = useNavigate();
  const { attemptId } = useParams<{ attemptId: string }>();

  return (
    <div className="instructions-container">
      <div className="instructions-card">
        <h2>Exam Instructions</h2>

        <ul className="instructions-list">
          <li>Do not refresh the page</li>
          <li>Do not switch tabs</li>
          <li>Each question has one correct answer</li>
          <li>Exam duration: 10 minutes</li>
          <li>No Negative marking</li>
          <li>Click "Start Exam" to begin</li>
        </ul>

        <button
          className="start-btn"
          onClick={() => navigate(`/attempt/${attemptId}`)}
        >
          Start Exam
        </button>
      </div>
    </div>
  );
}
