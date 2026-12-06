import { useEffect, useState } from "react";
import { getAllPlacements } from "../../api/adminApi";
import "./Placements.css";

export default function Placements() {
  const [placements, setPlacements] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  async function fetchPlacements() {
    try {
      const response = await getAllPlacements();
      setPlacements(response.data);
    } catch (err) {
      setError(err.response?.data?.message || "Unable to load placements.");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    fetchPlacements();
  }, []);

  function formatDeadline(deadline) {
    if (!deadline) return "Not specified";

    return new Date(deadline).toLocaleDateString("en-IN", {
      day: "numeric",
      month: "short",
      year: "numeric",
    });
  }

  return (
    <div className="placements-page">
      <header className="placements-header">
        <div>
          <p className="admin-eyebrow">ADMINISTRATION</p>
          <h1>Manage Placements</h1>
          <p>View and manage all placement opportunities.</p>
        </div>

        <button
          className="create-placement-button"
          onClick={() => (window.location.href = "/admin/placements/create")}
        >
          + Create Placement
        </button>
      </header>

      <section className="placements-table-card">
        <div className="placements-table-heading">
          <h2>All Placements</h2>
          <span>{placements.length} placements</span>
        </div>

        {loading && <p className="placements-message">Loading placements...</p>}

        {error && <p className="placements-error">{error}</p>}

        {!loading && !error && placements.length === 0 && (
          <p className="placements-message">
            No placements have been created yet.
          </p>
        )}

        {!loading && !error && placements.length > 0 && (
          <div className="placements-table-wrapper">
            <table className="placements-table">
              <thead>
                <tr>
                  <th>Organisation & Profile</th>
                  <th>Intake</th>
                  <th>Minimum CGPA</th>
                  <th>Deadline</th>
                  <th>Status</th>
                </tr>
              </thead>

              <tbody>
                {placements.map((placement) => (
                  <tr key={placement.id}>
                    <td>
                      <strong>{placement.profile}</strong>
                      <span>{placement.organisationName}</span>
                    </td>

                    <td>{placement.intake}</td>

                    <td>{placement.minimumCgpa}</td>

                    <td>{formatDeadline(placement.applicationDeadline)}</td>

                    <td>
                      <span
                        className={`admin-status status-${placement.status.toLowerCase()}`}
                      >
                        {placement.status}
                      </span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>
    </div>
  );
}
