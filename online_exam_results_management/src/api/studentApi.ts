import axios from "./axiosInstance";
import type { StudentResponse } from "../models/Student";
/**
 * Student API Service
 * This file contains all HTTP calls related to Student operations.
 */


/**
 * Adds a new student to the system
 * @param data - Student object to be sent to the backend
 * @returns Axios Promise with the created student response
 */
export const addStudent = (data: StudentResponse) =>
  axios.post("/students", data);



/**
 * Fetches all students from the backend
 * @returns Axios Promise containing an array of students
 */
export const getAllStudents = () =>
  axios.get<StudentResponse[]>("/students");
