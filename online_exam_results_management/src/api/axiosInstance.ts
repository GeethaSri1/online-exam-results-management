import axios from "axios";

/**
 * Centralized Axios instance for the frontend application
 * This instance is used to make all HTTP requests to the backend.
 * Includes JWT token in Authorization header automatically.
 */

const axiosInstance = axios.create({
  // Base URL of the backend server
  // All API endpoints will be appended to this URL
  baseURL: "http://localhost:8080",

  // Default headers sent with every HTTP request
  headers: {
    "Content-Type": "application/json"
  }
});

/**
 * Request interceptor
 * Automatically attaches JWT token from localStorage to every request
 */
axiosInstance.interceptors.request.use(
  (config) => {
    // Get JWT token from localStorage
    const token = localStorage.getItem("token");

    // If token exists, add it to Authorization header
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }

    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

/**
 * Response interceptor
 * Handles 401/403 errors - doesn't automatically redirect
 * Let components decide how to handle auth errors
 */
axiosInstance.interceptors.response.use(
  (response) => {
    return response;
  },
  (error) => {
    // Don't automatically redirect on 401/403
    // Let the component handle the error
    if (error.response?.status === 401 || error.response?.status === 403) {
      console.warn("Authentication error:", error.response.status);
      // Optionally clear token only if it's a true logout (not from PrivateRoute)
      // Don't clear here - let PrivateRoute handle redirects
    }

    return Promise.reject(error);
  }
);

export default axiosInstance;
