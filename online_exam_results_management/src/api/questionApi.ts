import axios from "./axiosInstance";
import type { Question } from "../models/Question";

export const addQuestions = (
  teacherId: string,
  examId: string,
  questions: Question[]
) =>
  axios.post(`/teachers/${teacherId}/exams/${examId}/questions`, questions);

export const getQuestionsForAttempt = (attemptId: string) =>
  axios.get(`/questions/examattempt/${attemptId}`);

/**
 * Get all questions for a specific exam
 */
export const getQuestionsByExam = (examId: string) =>
  axios.get(`/questions/exam/${examId}`);

/**
 * Delete a specific question by ID
 */
export const deleteQuestion = (questionId: string) =>
  axios.delete(`/questions/${questionId}`);
