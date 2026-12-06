import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { createPlacement, getAdminLookups } from "../../api/adminApi";
import "./CreatePlacement.css";

const emptyFilter = {
  domainId: "",
  specialisationId: "",
};

export default function CreatePlacement() {
  const navigate = useNavigate();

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
    async function fetchLookups() {
      try {
        const response = await getAdminLookups();
        setLookups(response.data);
      } catch (err) {
        setError(err.response?.data?.message || "Unable to load form options.");
      } finally {
        setLoading(false);
      }
    }

    fetchLookups();
  }, []);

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

    // Every added filter must have at least one criterion.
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

      await createPlacement(placementData);

      setSuccess("Placement created successfully as DRAFT.");

      setTimeout(() => {
        navigate("/admin/placements");
      }, 1200);
    } catch (err) {
      setError(
        err.response?.data?.message ||
          "Unable to create placement. Please check your inputs.",
      );
    } finally {
      setSubmitting(false);
    }
  }

  if (loading) {
    return <p>Loading placement form...</p>;
  }

  return (
    <div className="create-placement-page">
      <header className="create-placement-header">
        <div>
          <p className="admin-eyebrow">ADMINISTRATION</p>
          <h1>Create Placement</h1>
          <p>Add a new placement opportunity for students.</p>
        </div>

        <span className="create-draft-badge">Initial status: DRAFT</span>
      </header>

      {error && <div className="create-form-error">{error}</div>}
      {success && <div className="create-form-success">{success}</div>}

      <form className="create-placement-form" onSubmit={handleSubmit}>
        <section className="create-form-section">
          <h2>Basic Information</h2>
          <p>Enter the organisation and job details.</p>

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
              placeholder="e.g. Software Development Engineer"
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
              placeholder="Describe the role and responsibilities..."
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
                placeholder="e.g. 10"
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
                placeholder="e.g. 7.00"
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
            {submitting ? "Creating..." : "Create Placement"}
          </button>
        </div>
      </form>
    </div>
  );
}
