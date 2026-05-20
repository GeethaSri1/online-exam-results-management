import axios from "axios";
import axiosInstance from "./axiosInstance";

/**
 * Teacher login with JWT token
 * Uses plain axios (not axiosInstance) to avoid JWT interceptors on login endpoint
 * @param teacherId - Teacher ID
 * @param password - Teacher password
 * @returns Promise with token and teacher info
 */
export const teacherLogin = (teacherId: string, password: string) =>
  axios.post("http://localhost:8080/teachers/login", {
    userId: teacherId,
    password: password
  });

/**
 * Add questions to an exam
 * @param teacherId - Teacher ID
 * @param examId - Exam ID
 * @param questions - Array of question objects
 * @returns Promise with created questions
 */
export const addQuestions = (teacherId: string, examId: string, questions: unknown[]) =>
  axiosInstance.post(
    `/teachers/${teacherId}/exams/${examId}/questions`,
    questions
  );

/**
 * Get teacher information by teacher ID
 * @param teacherId - Teacher ID
 * @returns Promise with teacher info
 */
export const getTeacherById = (teacherId: string) =>
  axiosInstance.get(`/teachers/${teacherId}`);
