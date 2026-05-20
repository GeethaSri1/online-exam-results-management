export interface Question {
  id?: string;
  _id?: string;
  questionText: string;
  optionA: string;
  optionB: string;
  optionC: string;
  optionD: string;

  correctAnswer?: string;
}
