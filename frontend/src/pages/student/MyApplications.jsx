import { useEffect, useState } from "react";
import { useAuth } from "../../auth/AuthContext";
import { getApplicationHistory } from "../../api/studentApi";

import "./MyApplications.css";

export default function MyApplications() {
  const { user } = useAuth();

  const [applications, setApplications] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    async function fetchApplications() {
      try {
        const response = await getApplicationHistory(user.studentId);
        setApplications(response.data);
      } catch (err) {
        setError(
          err.response?.data?.message || "Unable to load your applications.",
        );
      } finally {
        setLoading(false);
      }
    }

    if (user?.studentId) {
      fetchApplications();
    }
  }, [user?.studentId]);

  function formatDate(date) {
    if (!date) return "—";

    return new Date(date).toLocaleDateString("en-IN", {
      day: "numeric",
      month: "short",
      year: "numeric",
    });
  }

  return (
    <div className="applications-page">
      <header className="applications-header">
        <div>
          <p>STUDENT PORTAL</p>
          <h1>My Applications</h1>
          <span>Track the placement opportunities you have applied for.</span>
        </div>

        <div className="applications-count">
          {loading ? "..." : applications.length}
          <small>Applications Submitted</small>
        </div>
      </header>

      {loading && <p>Loading your applications...</p>}

      {error && <p className="applications-error">{error}</p>}

      {!loading && !error && applications.length === 0 && (
        <div className="applications-empty">
          <h2>No applications yet</h2>
          <p>
            You haven't applied to any placement offers. Visit Eligible Offers
            to explore opportunities.
          </p>
        </div>
      )}

      {!loading && !error && applications.length > 0 && (
        <div className="applications-list">
          {applications.map((application) => (
            <article
              className="application-card"
              key={application.applicationId}
            >
              <div className="application-card-header">
                <div>
                  <p>{application.organisationName}</p>
                  <h2>{application.profile}</h2>
                </div>

                <span className="application-status">{application.status}</span>
              </div>

              <div className="application-details">
                <div>
                  <span>Applied On</span>
                  <strong>{formatDate(application.appliedAt)}</strong>
                </div>

                <div>
                  <span>CGPA at Application</span>
                  <strong>{application.cgpaAtApplication}</strong>
                </div>
              </div>
            </article>
          ))}
        </div>
      )}
    </div>
  );
}
