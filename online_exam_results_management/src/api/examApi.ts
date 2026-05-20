import axios from "./axiosInstance";

export const getExamsPaged = (
  search = "",
  page = 0,
  size = 5
) =>
  axios.get("/exams/paged", {
    params: { search, page, size }
  });

export const startExam = (rollNumber: string, examId: string) =>
  axios.post(`/examAttempt/${rollNumber}/exams/${examId}/start`);

export const getAllExams = () =>
  axios.get("/exams"); 

export const createExam = (exam: {
  subjectName: string;
  dateOfExam: string;
  isActive: boolean;
}) =>
  axios.post("/exams", exam);

/**
 * Delete an exam by ID
 */
export const deleteExam = (examId: string) =>
  axios.delete(`/exams/id/${examId}`);

/**
 * Get exam by ID
 */
export const getExamById = (examId: string) =>
  axios.get(`/exams/${examId}`);

