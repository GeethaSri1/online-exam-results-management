import { Outlet } from "react-router-dom";
import Navbar from "./components/Navbar";
import ErrorBoundary from "./components/ErrorBoundary";
import "./styles/error-boundary.css";

// Root layout component
// Contains common UI (Navbar) and renders child routes via Outlet
export default function App() {
  return (
    <ErrorBoundary>
      <>
        {/* Common navigation bar visible on all pages */}
        <Navbar />
        {/* Renders the matched child route component */}
        <Outlet />
      </>
    </ErrorBoundary>
  );
}
