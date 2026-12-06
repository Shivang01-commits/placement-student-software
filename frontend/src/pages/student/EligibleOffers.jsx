import { useEffect, useState } from "react";
import { useAuth } from "../../auth/AuthContext";
import { getEligibleOffers } from "../../api/studentApi";
import "./EligibleOffers.css";

export default function EligibleOffers() {
  const { user } = useAuth();

  const [offers, setOffers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    async function fetchOffers() {
      try {
        const response = await getEligibleOffers(user.studentId);
        setOffers(response.data);
      } catch (err) {
        setError(
          err.response?.data?.message ||
            "Unable to load eligible placement offers.",
        );
      } finally {
        setLoading(false);
      }
    }

    if (user?.studentId) {
      fetchOffers();
    }
  }, [user?.studentId]);

  function formatDeadline(deadline) {
    if (!deadline) return "Not specified";

    return new Date(deadline).toLocaleDateString("en-IN", {
      day: "numeric",
      month: "short",
      year: "numeric",
    });
  }

  return (
    <div className="offers-page">
      <header className="offers-header">
        <div>
          <p className="offers-eyebrow">STUDENT PORTAL</p>
          <h1>Eligible Placement Offers</h1>
          <p>Explore opportunities matching your academic profile.</p>
        </div>

        <div className="offers-count">
          {loading ? "..." : offers.length}
          <span>Available Offers</span>
        </div>
      </header>

      {loading && <p className="offers-message">Loading eligible offers...</p>}

      {error && <p className="offers-error">{error}</p>}

      {!loading && !error && offers.length === 0 && (
        <div className="empty-offers">
          <div>📋</div>
          <h2>No eligible offers right now</h2>
          <p>
            There are currently no placement offers matching your academic
            eligibility.
          </p>
        </div>
      )}

      {!loading && !error && offers.length > 0 && (
        <div className="offers-grid">
          {offers.map((offer) => (
            <article className="offer-card" key={offer.id}>
              <div className="offer-card-top">
                <div className="company-avatar">
                  {offer.organisationName?.charAt(0) ?? "C"}
                </div>

                <span className="eligible-badge">Eligible</span>
              </div>

              <p className="offer-company">{offer.organisationName}</p>

              <h2>{offer.profile}</h2>

              <p className="offer-description">
                {offer.description || "No description provided."}
              </p>

              <div className="offer-details">
                <div>
                  <span>Minimum CGPA</span>
                  <strong>{offer.minimumCgpa}</strong>
                </div>

                <div>
                  <span>Open Positions</span>
                  <strong>{offer.intake}</strong>
                </div>

                <div>
                  <span>Application Deadline</span>
                  <strong>{formatDeadline(offer.applicationDeadline)}</strong>
                </div>
              </div>

              <button
                className="offer-apply-button"
                onClick={() => {
                  window.location.href = `/student/apply/${offer.id}`;
                }}
              >
                View & Apply →
              </button>
            </article>
          ))}
        </div>
      )}
    </div>
  );
}
