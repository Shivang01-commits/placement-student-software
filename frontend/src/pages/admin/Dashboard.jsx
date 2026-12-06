import { useEffect, useState } from "react";
import { getAllPlacements } from "../../api/adminApi";
import "./Dashboard.css";

export default function AdminDashboard() {
  const [placements, setPlacements] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    async function fetchPlacements() {
      try {
        const response = await getAllPlacements();
        setPlacements(response.data);
      } catch (err) {
        setError(
          err.response?.data?.message || "Unable to load placement statistics.",
        );
      } finally {
        setLoading(false);
      }
    }

    fetchPlacements();
  }, []);

  const totalPlacements = placements.length;
  const openPlacements = placements.filter((p) => p.status === "OPEN").length;
  const draftPlacements = placements.filter((p) => p.status === "DRAFT").length;
  const closedPlacements = placements.filter(
    (p) => p.status === "CLOSED",
  ).length;

  const stats = [
    { title: "Total Placements", value: totalPlacements, icon: "▤" },
    { title: "Open Offers", value: openPlacements, icon: "◉" },
    { title: "Draft Offers", value: draftPlacements, icon: "◷" },
    { title: "Closed Offers", value: closedPlacements, icon: "✓" },
  ];

  return (
    <div className="admin-dashboard">
      <header className="admin-dashboard-header">
        <div>
          <p className="admin-eyebrow">ADMINISTRATION</p>
          <h1>Dashboard</h1>
          <p>Overview of placement activities and opportunities.</p>
        </div>
      </header>

      {error && <p className="admin-error">{error}</p>}

      <section className="admin-stats-grid">
        {stats.map((stat) => (
          <article className="admin-stat-card" key={stat.title}>
            <div className="admin-stat-icon">{stat.icon}</div>
            <div>
              <p>{stat.title}</p>
              <h2>{loading ? "..." : stat.value}</h2>
            </div>
          </article>
        ))}
      </section>

      <section className="admin-dashboard-section">
        <h2>Recent Placement Offers</h2>

        {loading ? (
          <p>Loading placements...</p>
        ) : placements.length === 0 ? (
          <p>No placement offers have been created yet.</p>
        ) : (
          <div className="admin-recent-list">
            {[...placements]
              .sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt))
              .slice(0, 5)
              .map((placement) => (
                <article className="admin-recent-item" key={placement.id}>
                  <div>
                    <h3>{placement.profile}</h3>
                    <p>{placement.organisationName}</p>
                  </div>

                  <span
                    className={`admin-status status-${placement.status.toLowerCase()}`}
                  >
                    {placement.status}
                  </span>
                </article>
              ))}
          </div>
        )}
      </section>
    </div>
  );
}
