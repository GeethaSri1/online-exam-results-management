import type{ ReactNode } from "react";
import { Navigate } from "react-router-dom";

interface PrivateRouteProps {
  children: ReactNode;
  requiredRole?: string; // Optional: specific role required (STUDENT, TEACHER)
}

/**
 * PrivateRoute Component
 * Protects routes by checking for JWT token in localStorage
 * Optionally validates required role for role-based access control
 * 
 * @param children - Components to render if authenticated
 * @param requiredRole - Optional role to validate (e.g., "STUDENT", "TEACHER")
 * @returns Protected component or redirect to login
 */
export default function PrivateRoute({ children, requiredRole }: PrivateRouteProps) {
  // Get token from localStorage
  const token = localStorage.getItem("token");
  
  // Get user role from localStorage
  const userRole = localStorage.getItem("role");

  // If no token, redirect to login
  if (!token) {
    return <Navigate to="/login" replace />;
  }

  // If specific role is required, check if user has it
  if (requiredRole && userRole !== requiredRole) {
    // User doesn't have required role - redirect to unauthorized page or home
    return <Navigate to="/" replace />;
  }

  // User is authenticated and has required role (if specified)
  return <>{children}</>;
}
