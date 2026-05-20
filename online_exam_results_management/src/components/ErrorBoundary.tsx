import React, { ReactNode, ErrorInfo } from "react";

interface Props {
  children: ReactNode;
}

interface State {
  hasError: boolean;
  error: Error | null;
}

/**
 * ErrorBoundary Component
 * Catches errors in child components and displays a user-friendly error UI
 */
export default class ErrorBoundary extends React.Component<Props, State> {
  constructor(props: Props) {
    super(props);
    this.state = {
      hasError: false,
      error: null,
    };
  }

  static getDerivedStateFromError(error: Error): State {
    return {
      hasError: true,
      error,
    };
  }

  componentDidCatch(error: Error, errorInfo: ErrorInfo) {
    console.error("Error caught by boundary:", error);
    console.error("Error info:", errorInfo);
  }

  handleReset = () => {
    this.setState({ hasError: false, error: null });
    window.location.href = "/";
  };

  render() {
    if (this.state.hasError) {
      return (
        <div className="error-boundary">
          <div className="error-container">
            <h1 className="error-title">Oops! Something went wrong</h1>
            
            <div className="error-icon">⚠️</div>
            
            <p className="error-message">
              We're sorry, but something unexpected happened.
            </p>

            {process.env.NODE_ENV === "development" && this.state.error && (
              <details className="error-details">
                <summary>Error Details (Development Only)</summary>
                <pre className="error-stack">
                  {this.state.error.toString()}
                  {"\n"}
                  {this.state.error.stack}
                </pre>
              </details>
            )}

            <div className="error-actions">
              <button 
                className="error-btn-retry"
                onClick={this.handleReset}
              >
                Go to Home
              </button>
              <button 
                className="error-btn-reload"
                onClick={() => window.location.reload()}
              >
                Reload Page
              </button>
            </div>

            <p className="error-support">
              If this problem persists, please contact support or try logging out and in again.
            </p>
          </div>
        </div>
      );
    }

    return this.props.children;
  }
}
