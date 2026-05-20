import { useParams } from "react-router-dom";
import QuestionPaper from "./QuestionsPaper";

export default function Attempt() {
  const { attemptId } = useParams<{ attemptId: string }>();

  if (!attemptId) {
    return <p>Invalid attempt</p>;
  }
  return <QuestionPaper />;
}
