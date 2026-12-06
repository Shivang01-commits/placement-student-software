import { useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import { useAuth } from "../../auth/AuthContext";
import { submitApplication } from "../../api/applicationApi";

import "./Apply.css";

export default function Apply() {
  const { placementId } = useParams();
  const navigate = useNavigate();
  const { user } = useAuth();

  const [cv, setCv] = useState(null);
  const [about, setAbout] = useState("");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  function handleFileChange(event) {
    const file = event.target.files[0];

    setError("");
    setCv(null);

    if (!file) return;

    const allowedTypes = [
      "application/pdf",
      "application/msword",
      "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
    ];

    if (!allowedTypes.includes(file.type)) {
      setError("Please upload a PDF, DOC or DOCX file.");
      event.target.value = "";
      return;
    }

    if (file.size > 5 * 1024 * 1024) {
      setError("CV size must not exceed 5 MB.");
      event.target.value = "";
      return;
    }

    setCv(file);
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setError("");
    setSuccess("");

    if (!cv) {
      setError("Please upload your CV before submitting.");
      return;
    }

    try {
      setLoading(true);

      await submitApplication(user.studentId, placementId, cv, about);

      setSuccess("Your application was submitted successfully!");
    } catch (err) {
      setError(
        err.response?.data?.message ||
          "Unable to submit your application. Please try again.",
      );
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="apply-page">
      <header className="apply-header">
        <p>STUDENT PORTAL</p>
        <h1>Apply for Placement</h1>
        <span>Submit your CV and complete your application.</span>
      </header>

      <form className="apply-form" onSubmit={handleSubmit}>
        <div className="apply-field">
          <label>Student Name</label>
          <input
            type="text"
            value={`${user?.firstName ?? ""} ${user?.lastName ?? ""}`.trim()}
            disabled
          />
        </div>

        <div className="apply-field">
          <label>Email</label>
          <input type="email" value={user?.email ?? ""} disabled />
        </div>

        <div className="apply-field">
          <label>Upload CV *</label>
          <input
            type="file"
            accept=".pdf,.doc,.docx"
            onChange={handleFileChange}
          />
          <small>PDF, DOC or DOCX. Maximum file size: 5 MB.</small>

          {cv && <p className="selected-file">Selected: {cv.name}</p>}
        </div>

        <div className="apply-field">
          <label>About Yourself (Optional)</label>
          <textarea
            rows="5"
            value={about}
            onChange={(event) => setAbout(event.target.value)}
            placeholder="Briefly describe your skills, interests and experience..."
          />
        </div>

        {error && <p className="apply-error">{error}</p>}
        {success && <p className="apply-success">{success}</p>}

        {success ? (
          <button
            type="button"
            className="apply-submit"
            onClick={() => navigate("/student/applications")}
          >
            View My Applications
          </button>
        ) : (
          <button type="submit" className="apply-submit" disabled={loading}>
            {loading ? "Submitting..." : "Submit Application"}
          </button>
        )}

        <button
          type="button"
          className="apply-back"
          onClick={() => navigate("/student/offers")}
        >
          Back to Eligible Offers
        </button>
      </form>
    </div>
  );
}
