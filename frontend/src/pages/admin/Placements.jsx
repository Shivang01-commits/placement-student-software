import { useEffect, useState } from "react";
import "./Placements.css";
import {
  getAllPlacements,
  getPlacementApplicants,
  updatePlacementStatus,
} from "../../api/adminApi";

export default function Placements() {
  const [placements, setPlacements] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const [selectedPlacement, setSelectedPlacement] = useState(null);
  const [applicants, setApplicants] = useState([]);
  const [applicantsLoading, setApplicantsLoading] = useState(false);
  const [applicantsError, setApplicantsError] = useState("");

  const [updatingStatusId, setUpdatingStatusId] = useState(null);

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

  async function viewApplicants(placement) {
    setSelectedPlacement(placement);
    setApplicants([]);
    setApplicantsError("");
    setApplicantsLoading(true);

    try {
      const response = await getPlacementApplicants(placement.id);
      setApplicants(response.data);
    } catch (err) {
      setApplicantsError(
        err.response?.data?.message || "Unable to load applicants.",
      );
    } finally {
      setApplicantsLoading(false);
    }
  }

  async function handleStatusChange(placementId, newStatus) {
    try {
      setUpdatingStatusId(placementId);

      await updatePlacementStatus(placementId, newStatus);

      setPlacements((previous) =>
        previous.map((placement) =>
          placement.id === placementId
            ? { ...placement, status: newStatus }
            : placement,
        ),
      );
    } catch (err) {
      alert(
        err.response?.data?.message || "Unable to update placement status.",
      );
    } finally {
      setUpdatingStatusId(null);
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
                  <th>Actions</th>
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
                      <div className="placement-status-control">
                        <span
                          className={`admin-status status-${placement.status.toLowerCase()}`}
                        >
                          {placement.status}
                        </span>

                        <select
                          value={placement.status}
                          disabled={updatingStatusId === placement.id}
                          onChange={(event) =>
                            handleStatusChange(placement.id, event.target.value)
                          }
                        >
                          <option value="DRAFT">Draft</option>
                          <option value="OPEN">Open</option>
                          <option value="CLOSED">Closed</option>
                        </select>
                      </div>
                    </td>

                    <td className="placement-actions">
                      <button
                        className="view-applicants-button"
                        onClick={() => viewApplicants(placement)}
                      >
                        View Applicants
                      </button>

                      <button
                        className="edit-placement-button"
                        onClick={() =>
                          (window.location.href = `/admin/placements/edit/${placement.id}`)
                        }
                      >
                        Edit
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>

      {selectedPlacement && (
        <section className="placements-table-card applicants-section">
          <div className="placements-table-heading">
            <div>
              <h2>Applicants</h2>
              <p>
                {selectedPlacement.profile} —{" "}
                {selectedPlacement.organisationName}
              </p>
            </div>

            <button onClick={() => setSelectedPlacement(null)}>Close</button>
          </div>

          {applicantsLoading && (
            <p className="placements-message">Loading applicants...</p>
          )}

          {applicantsError && (
            <p className="placements-error">{applicantsError}</p>
          )}

          {!applicantsLoading &&
            !applicantsError &&
            applicants.length === 0 && (
              <p className="placements-message">
                No applicants have applied for this placement yet.
              </p>
            )}

          {!applicantsLoading && !applicantsError && applicants.length > 0 && (
            <div className="placements-table-wrapper">
              <table className="placements-table">
                <thead>
                  <tr>
                    <th>Student</th>
                    <th>Roll Number</th>
                    <th>Email</th>
                    <th>Domain</th>
                    <th>Specialisation</th>
                    <th>CGPA</th>
                    <th>Applied On</th>
                  </tr>
                </thead>

                <tbody>
                  {applicants.map((applicant) => (
                    <tr key={applicant.applicationId}>
                      <td>
                        {applicant.firstName} {applicant.lastName}
                      </td>
                      <td>{applicant.rollNumber}</td>
                      <td>{applicant.email}</td>
                      <td>{applicant.domain}</td>
                      <td>{applicant.specialisation}</td>
                      <td>{applicant.cgpaAtApplication}</td>
                      <td>{formatDeadline(applicant.appliedAt)}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </section>
      )}
    </div>
  );
}
