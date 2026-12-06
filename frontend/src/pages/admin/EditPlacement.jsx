import { useEffect, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import {
  getAllPlacements,
  getAdminLookups,
  updatePlacement,
} from "../../api/adminApi";
import "./CreatePlacement.css";

const emptyFilter = {
  domainId: "",
  specialisationId: "",
};

// Convert an ISO date into the format required by datetime-local.
function toLocalDateTime(value) {
  if (!value) return "";

  const date = new Date(value);
  const offset = date.getTimezoneOffset() * 60000;

  return new Date(date.getTime() - offset).toISOString().slice(0, 16);
}

export default function EditPlacement() {
  const navigate = useNavigate();
  const { placementId } = useParams();

  const [lookups, setLookups] = useState({
    organisations: [],
    domains: [],
    specialisations: [],
  });

  const [form, setForm] = useState({
    organisationId: "",
    profile: "",
    description: "",
    intake: "",
    minimumCgpa: "",
    applicationDeadline: "",
  });

  const [filters, setFilters] = useState([]);
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  useEffect(() => {
    async function loadPlacement() {
      try {
        const [lookupsResponse, placementsResponse] = await Promise.all([
          getAdminLookups(),
          getAllPlacements(),
        ]);

        setLookups(lookupsResponse.data);

        const placement = placementsResponse.data.find(
          (item) => String(item.id) === String(placementId),
        );

        if (!placement) {
          setError("Placement not found.");
          return;
        }

        setForm({
          organisationId: String(placement.organisationId),
          profile: placement.profile || "",
          description: placement.description || "",
          intake: String(placement.intake),
          minimumCgpa: String(placement.minimumCgpa),
          applicationDeadline: toLocalDateTime(placement.applicationDeadline),
        });

        setFilters(
          (placement.filters || []).map((filter) => ({
            domainId: filter.domainId ? String(filter.domainId) : "",
            specialisationId: filter.specialisationId
              ? String(filter.specialisationId)
              : "",
          })),
        );
      } catch (err) {
        setError(
          err.response?.data?.message || "Unable to load placement details.",
        );
      } finally {
        setLoading(false);
      }
    }

    loadPlacement();
  }, [placementId]);

  function handleChange(event) {
    const { name, value } = event.target;

    setForm((previous) => ({
      ...previous,
      [name]: value,
    }));
  }

  function addFilter() {
    setFilters((previous) => [...previous, { ...emptyFilter }]);
  }

  function updateFilter(index, field, value) {
    setFilters((previous) =>
      previous.map((filter, i) =>
        i === index ? { ...filter, [field]: value } : filter,
      ),
    );
  }

  function removeFilter(index) {
    setFilters((previous) => previous.filter((_, i) => i !== index));
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setError("");
    setSuccess("");

    const hasInvalidFilter = filters.some(
      (filter) => !filter.domainId && !filter.specialisationId,
    );

    if (hasInvalidFilter) {
      setError(
        "Each eligibility filter must specify a domain or specialisation.",
      );
      return;
    }

    const placementData = {
      organisationId: Number(form.organisationId),
      profile: form.profile.trim(),
      description: form.description.trim(),
      intake: Number(form.intake),
      minimumCgpa: Number(form.minimumCgpa),
      applicationDeadline: form.applicationDeadline
        ? new Date(form.applicationDeadline).toISOString()
        : null,
      filters: filters.map((filter) => ({
        domainId: filter.domainId ? Number(filter.domainId) : null,
        specialisationId: filter.specialisationId
          ? Number(filter.specialisationId)
          : null,
      })),
    };

    try {
      setSubmitting(true);

      await updatePlacement(placementId, placementData);

      setSuccess("Placement updated successfully.");

      setTimeout(() => {
        navigate("/admin/placements");
      }, 1200);
    } catch (err) {
      setError(
        err.response?.data?.message ||
          "Unable to update placement. Please check your inputs.",
      );
    } finally {
      setSubmitting(false);
    }
  }

  if (loading) {
    return <p>Loading placement details...</p>;
  }

  return (
    <div className="create-placement-page">
      <header className="create-placement-header">
        <div>
          <p className="admin-eyebrow">ADMINISTRATION</p>
          <h1>Edit Placement</h1>
          <p>Update the placement opportunity and eligibility criteria.</p>
        </div>
      </header>

      {error && <div className="create-form-error">{error}</div>}
      {success && <div className="create-form-success">{success}</div>}

      <form className="create-placement-form" onSubmit={handleSubmit}>
        <section className="create-form-section">
          <h2>Basic Information</h2>
          <p>Update the organisation and job details.</p>

          <div className="create-form-field">
            <label>Organisation *</label>
            <select
              name="organisationId"
              value={form.organisationId}
              onChange={handleChange}
              required
            >
              <option value="">Select organisation</option>
              {lookups.organisations.map((organisation) => (
                <option key={organisation.id} value={organisation.id}>
                  {organisation.name}
                </option>
              ))}
            </select>
          </div>

          <div className="create-form-field">
            <label>Job Profile *</label>
            <input
              name="profile"
              value={form.profile}
              onChange={handleChange}
              maxLength={150}
              required
            />
          </div>

          <div className="create-form-field">
            <label>Description</label>
            <textarea
              name="description"
              value={form.description}
              onChange={handleChange}
              maxLength={2000}
              rows={4}
            />
          </div>

          <div className="create-form-grid">
            <div className="create-form-field">
              <label>Intake *</label>
              <input
                type="number"
                name="intake"
                value={form.intake}
                onChange={handleChange}
                min="1"
                required
              />
            </div>

            <div className="create-form-field">
              <label>Minimum CGPA *</label>
              <input
                type="number"
                name="minimumCgpa"
                value={form.minimumCgpa}
                onChange={handleChange}
                min="0"
                max="10"
                step="0.01"
                required
              />
            </div>
          </div>

          <div className="create-form-field">
            <label>Application Deadline</label>
            <input
              type="datetime-local"
              name="applicationDeadline"
              value={form.applicationDeadline}
              onChange={handleChange}
            />
            <small>Leave empty if there is no deadline.</small>
          </div>
        </section>

        <section className="create-form-section">
          <div className="create-filter-heading">
            <div>
              <h2>Eligibility Criteria</h2>
              <p>Add allowed domain and specialisation combinations.</p>
            </div>

            <button
              type="button"
              className="add-filter-button"
              onClick={addFilter}
            >
              + Add Filter
            </button>
          </div>

          {filters.length === 0 && (
            <div className="no-filters-message">
              No eligibility restrictions added. All eligible students can view
              this offer, subject to the CGPA requirement.
            </div>
          )}

          {filters.map((filter, index) => (
            <div className="eligibility-filter-row" key={index}>
              <div className="create-form-field">
                <label>Domain</label>
                <select
                  value={filter.domainId}
                  onChange={(event) =>
                    updateFilter(index, "domainId", event.target.value)
                  }
                >
                  <option value="">Any domain</option>
                  {lookups.domains.map((domain) => (
                    <option key={domain.id} value={domain.id}>
                      {domain.name}
                    </option>
                  ))}
                </select>
              </div>

              <div className="create-form-field">
                <label>Specialisation</label>
                <select
                  value={filter.specialisationId}
                  onChange={(event) =>
                    updateFilter(index, "specialisationId", event.target.value)
                  }
                >
                  <option value="">Any specialisation</option>
                  {lookups.specialisations.map((specialisation) => (
                    <option key={specialisation.id} value={specialisation.id}>
                      {specialisation.name}
                    </option>
                  ))}
                </select>
              </div>

              <button
                type="button"
                className="remove-filter-button"
                onClick={() => removeFilter(index)}
              >
                Remove
              </button>
            </div>
          ))}

          <small className="filter-help">
            Each row represents one allowed combination. Leave one dropdown
            unrestricted if that dimension should accept all.
          </small>
        </section>

        <div className="create-form-actions">
          <button
            type="button"
            className="cancel-create-button"
            onClick={() => navigate("/admin/placements")}
          >
            Cancel
          </button>

          <button
            type="submit"
            className="submit-create-button"
            disabled={submitting}
          >
            {submitting ? "Updating..." : "Update Placement"}
          </button>
        </div>
      </form>
    </div>
  );
}
