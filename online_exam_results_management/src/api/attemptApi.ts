import axios from "./axiosInstance";

export const submitAttempt = (attemptId: string, answers: string[]) =>
  axios.post("/examAttempt/submit", answers, {
    params: { attemptId }
  });

export const getAttemptResult = (attemptId: string) =>
  axios.get(`/examAttempt/${attemptId}/result`);

export const getReview = (attemptId: string) =>
  axios.get(`/examAttempt/${attemptId}/review`);
