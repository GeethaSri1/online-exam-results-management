/**
 * DTO for exam results summary
 * Contains student info, score, and accuracy for an exam result
 */
export interface ExamResultsSummary {
  studentName: string;
  rollNumber: string;
  score: number;
  totalQuestions: number;
  accuracy: number;
  passed: boolean;
  submitted: boolean;
}
