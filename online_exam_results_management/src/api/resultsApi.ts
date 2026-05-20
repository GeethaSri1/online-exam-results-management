import axiosInstance from "./axiosInstance";

/**
 * Fetch exam results for a specific exam
 * Shows all students who attempted the exam with their scores and accuracy
 * 
 * @param examId - ID of the exam
 * @returns Promise with array of exam results
 */
export const getExamResults = (examId: string) =>
  axiosInstance.get(`/teachers/exams/${examId}/results`);
