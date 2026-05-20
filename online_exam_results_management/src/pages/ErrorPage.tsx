import { useNavigate } from "react-router-dom";
import "../styles/error-page.css";

/**
 * Error Page Component
 * Displayed when routes don't match or errors occur
 */
export default function ErrorPage() {
  const navigate = useNavigate();

  return (
    <div className="error-page">
      <div className="error-page-container">
        <div className="error-page-icon">404</div>
        
        <h1 className="error-page-title">Page Not Found</h1>
        
        <p className="error-page-description">
          Sorry, we couldn't find the page you're looking for.
        </p>

        <div className="error-page-actions">
          <button 
            className="error-page-btn primary"
            onClick={() => navigate("/")}
          >
            Go to Home
          </button>
          <button 
            className="error-page-btn secondary"
            onClick={() => navigate(-1)}
          >
            Go Back
          </button>
        </div>
      </div>
    </div>
  );
}
