import { useState, useEffect } from "react";
import { getAllExams, createExam, deleteExam } from "../../api/examApi";
import { getTeacherById } from "../../api/teacherApi";
import { useNavigate } from "react-router-dom";
import type { Exam } from "../../models/Exam";
import "../../styles/teacher.css";

/**
 * Teacher Dashboard Component
 * Shows list of all created exams and option to create new exam
 * Teachers can navigate to add questions for each exam
 */
export default function TeacherDashboard() {
  // Get teacher ID from localStorage
  const teacherId = localStorage.getItem("userId");
  const navigate = useNavigate();

  // State to store all exams
  const [exams, setExams] = useState<Exam[]>([]);
  // State to track loading
  const [loading, setLoading] = useState(true);
  // State to show/hide create exam form
  const [showCreateForm, setShowCreateForm] = useState(false);
  // Form inputs
  const [subjectName, setSubjectName] = useState("");
  const [dateOfExam, setDate] = useState("");
  const [createLoading, setCreateLoading] = useState(false);
  const [error, setError] = useState("");
  // Search state
  const [searchQuery, setSearchQuery] = useState("");

  /**
   * Load all exams on component mount
   */
  useEffect(() => {
    if (teacherId) {
      fetchExams();
    } else {
      setLoading(false);
    }
  }, [teacherId]);

  const fetchExams = async () => {
    try {
      setLoading(true);
      const res = await getAllExams();
      console.log("Exams loaded from API:", res.data);
      
      // Enhance exams with teacher names if missing
      const enhancedExams = await Promise.all(
        (res.data || []).map(async (exam: Exam) => {
          console.log(`Processing exam: ${exam.subjectName}`, {
            id: exam.id,
            createdByTeacherId: exam.createdByTeacherId,
            createdByTeacherName: exam.createdByTeacherName
          });
          
          // If teacher name is missing or "Unknown Teacher", try to fetch it
          if ((!exam.createdByTeacherName || exam.createdByTeacherName === "Unknown Teacher") && exam.createdByTeacherId) {
            try {
              console.log(`Fetching teacher info for ID: ${exam.createdByTeacherId}`);
              const teacherRes = await getTeacherById(exam.createdByTeacherId);
              console.log(`Teacher fetched:`, teacherRes.data);
              
              const teacherName = teacherRes.data?.name || teacherRes.data?.teacherId || exam.createdByTeacherId;
              return {
                ...exam,
                createdByTeacherName: teacherName
              };
            } catch (err) {
              console.error(`Failed to fetch teacher ${exam.createdByTeacherId}:`, err);
              // Fallback to showing the teacher ID
              return {
                ...exam,
                createdByTeacherName: exam.createdByTeacherId
              };
            }
          }
          return exam;
        })
      );
      
      console.log("Enhanced exams:", enhancedExams);
      setExams(enhancedExams);
      setError("");
    } catch (err: any) {
      console.error("Failed to fetch exams:", err);
      const errorMsg = err.response?.data?.message || err.message || "Failed to load exams";
      console.error("Error details:", err.response?.status, errorMsg);
      setError(errorMsg);
      setExams([]); // Clear exams on error
    } finally {
      setLoading(false);
    }
  };

  /**
   * Handle creating a new exam
   */
  const handleCreateExam = async () => {
    if (!subjectName.trim() || !dateOfExam.trim()) {
      setError("Please fill in all fields");
      return;
    }

    try {
      setCreateLoading(true);
      setError("");
      const res = await createExam({ 
        subjectName, 
        dateOfExam, 
        isActive: true 
      });

      // Store the newly created exam ID to add questions
      localStorage.setItem("examId", res.data.id);
      
      // Reset form
      setSubjectName("");
      setDate("");
      setShowCreateForm(false);

      // Refresh exam list
      await fetchExams();
      
      // Navigate to add questions page for this exam
      navigate("/teacher/add-questions");
    } catch (err: any) {
      console.error("Failed to create exam:", err);
      setError(err.response?.data?.message || "Failed to create exam");
    } finally {
      setCreateLoading(false);
    }
  };

  /**
   * Navigate to add questions page for specific exam
   */
  const handleAddQuestions = (examId: string) => {
    localStorage.setItem("examId", examId);
    navigate("/teacher/add-questions");
  };

  const handleManageQuestions = (examId: string) => {
    localStorage.setItem("examId", examId);
    navigate("/teacher/manage-questions");
  };

  /**
   * Navigate to view exam results
   */
  const handleViewResults = (examId: string) => {
    navigate(`/teacher/results/${examId}`);
  };

  /**
   * Filter exams based on search query
   */
  const filteredExams = exams.filter((exam) =>
    exam.subjectName.toLowerCase().includes(searchQuery.toLowerCase())
  );

  /**
   * Handle deleting an exam
   */
  const handleDeleteExam = async (examId: string, subjectName: string) => {
    if (!window.confirm(`Are you sure you want to delete the exam "${subjectName}"? This action cannot be undone.`)) {
      return;
    }

    try {
      setError("");
      await deleteExam(examId);
      
      // Remove from local state
      setExams(exams.filter(exam => exam.id !== examId));
      
      alert("Exam deleted successfully!");
    } catch (err: any) {
      console.error("Failed to delete exam:", err);
      const errorMsg = err.response?.data?.message || "Failed to delete exam";
      setError(errorMsg);
    }
  };

  return (
    <div className="teacher-page">
      <h2>Teacher Dashboard</h2>

      {!teacherId && (
        <p className="error-text">Session expired. Please login again.</p>
      )}

      {error && <p style={{ color: "red" }}>{error}</p>}

      {/* Create Exam Section */}
      <div className="create-exam-section">
        {!showCreateForm ? (
          <button 
            className="teacher-btn" 
            onClick={() => setShowCreateForm(true)}
          >
            + Create New Exam
          </button>
        ) : (
          <div className="create-exam-form">
            <h3>Create New Exam</h3>
            <input
              placeholder="Subject Name"
              value={subjectName}
              onChange={e => setSubjectName(e.target.value)}
            />
            <input
              type="date"
              value={dateOfExam}
              onChange={e => setDate(e.target.value)}
            />
            <div className="form-buttons">
              <button 
                className="teacher-btn" 
                onClick={handleCreateExam}
                disabled={createLoading}
              >
                {createLoading ? "Creating..." : "Create Exam"}
              </button>
              <button 
                className="cancel-btn" 
                onClick={() => {
                  setShowCreateForm(false);
                  setSubjectName("");
                  setDate("");
                  setError("");
                }}
              >
                Cancel
              </button>
            </div>
          </div>
        )}
      </div>

      {/* Exams List Section */}
      <div className="existing-exams">
        <div className="exams-header">
          <h3>All Exams</h3>
          <div className="search-box">
            <input
              type="text"
              placeholder="🔍 Search exams by subject name..."
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              className="search-input"
            />
            {searchQuery && (
              <button
                className="clear-search"
                onClick={() => setSearchQuery("")}
                title="Clear search"
              >
                ✕
              </button>
            )}
          </div>
        </div>

        {loading ? (
          <p>Loading exams...</p>
        ) : exams.length > 0 ? (
          <>
            {filteredExams.length > 0 ? (
              <table>
                <thead>
                  <tr>
                    <th>Subject</th>
                    <th>Date</th>
                    <th>Status</th>
                    <th>Created By</th>
                    <th>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {filteredExams.map((exam) => {
                    // Determine creator name to display
                    const creatorName = exam.createdByTeacherName && exam.createdByTeacherName !== "Unknown Teacher" 
                      ? exam.createdByTeacherName 
                      : (exam.createdByTeacherId ? `Teacher: ${exam.createdByTeacherId}` : "Unknown");
                    
                    return (
                      <tr key={exam.id}>
                        <td>{exam.subjectName}</td>
                        <td>{exam.dateOfExam}</td>
                        <td>{exam.isActive ? "Active" : "Inactive"}</td>
                        <td className="created-by" title={exam.createdByTeacherId}>{creatorName}</td>
                        <td>
                          <div className="action-buttons">
                            <button 
                              className="action-btn add-btn"
                              onClick={() => handleAddQuestions(exam.id)}
                              title="Add new questions to this exam"
                            >
                              + Add Questions
                            </button>
                            <button 
                              className="action-btn manage-btn"
                              onClick={() => handleManageQuestions(exam.id)}
                              title="Edit or delete questions for this exam"
                            >
                              ⚙ Manage Questions
                            </button>
                            <button 
                              className="action-btn results-btn"
                              onClick={() => handleViewResults(exam.id)}
                              title="View results for this exam"
                            >
                              📊 View Results
                            </button>
                            <button 
                              className="action-btn delete-exam-btn"
                              onClick={() => handleDeleteExam(exam.id, exam.subjectName)}
                              title="Delete this entire exam"
                            >
                              🗑 Delete Exam
                            </button>
                          </div>
                        </td>
                      </tr>
                    );
                  })}
                </tbody>
              </table>
            ) : (
              <p className="no-results">
                No exams found matching "<strong>{searchQuery}</strong>"
              </p>
            )}
          </>
        ) : (
          <p>No exams created yet. Create your first exam!</p>
        )}
      </div>
    </div>
  );
}
