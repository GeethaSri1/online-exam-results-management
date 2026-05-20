import "../styles/home.css";

// Home page component
// Acts as the landing page for the application
export default function Home() {
  return (
    <div className="center">
      <h1>Welcome to Online Exam Portal</h1>
      <h3>
        Please <a href="/register">register</a> or{" "}
        <a href="/login">login</a> to start your exam.
      </h3>
    </div>
  );
}
