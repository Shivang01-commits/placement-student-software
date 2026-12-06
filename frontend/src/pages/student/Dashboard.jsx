import { useEffect, useState } from "react";
import { useAuth } from "../../auth/AuthContext";
import { getEligibleOffers, getApplicationHistory } from "../../api/studentApi";

import "./Dashboard.css";
import { Link } from "react-router-dom";

export default function StudentDashboard() {
  const { user, logout } = useAuth();
  const [offers, setOffers] = useState([]);
  const [applications, setApplications] = useState([]);
  const [statsLoading, setStatsLoading] = useState(true);

  useEffect(() => {
    if (!user?.studentId) return;

    async function fetchDashboardData() {
      try {
        const [offersResponse, applicationsResponse] = await Promise.all([
          getEligibleOffers(user.studentId),
          getApplicationHistory(user.studentId),
        ]);

        setOffers(offersResponse.data);
        setApplications(applicationsResponse.data);
      } catch (error) {
        console.error("Failed to fetch dashboard statistics:", error);
      } finally {
        setStatsLoading(false);
      }
    }

    fetchDashboardData();
  }, [user?.studentId]);

  const fullName = `${user?.firstName ?? ""} ${user?.lastName ?? ""}`.trim();

  return (
    <div className="student-dashboard">
      {/* Sidebar */}
      <aside className="student-sidebar">
        <div className="student-brand">
          <div className="student-brand-logo">A</div>
          <h2>Academic ERP</h2>
        </div>

        <p className="sidebar-label">MAIN MENU</p>

        <nav className="student-nav">
          <Link to="/student/dashboard" className="active">
            <span>▦</span> Dashboard
          </Link>

          <Link to="/student/offers">
            <span>◈</span> Eligible Offers
          </Link>

          <Link to="/student/applications">
            <span>▤</span> My Applications
          </Link>
        </nav>

        <button className="student-logout" onClick={logout}>
          ↪ Sign Out
        </button>
      </aside>

      {/* Main content */}
      <main className="student-main">
        <header className="student-header">
          <div>
            <h1>Dashboard</h1>
            <p>Welcome to your placement portal.</p>
          </div>

          <div className="student-avatar">
            {user?.firstName?.charAt(0) ?? "S"}
          </div>
        </header>

        <section className="student-welcome">
          <div>
            <p className="welcome-small">STUDENT PORTAL</p>
            <h2>Hello, {fullName || "Student"}!</h2>
            <p>
              Explore placement opportunities and track your applications here.
            </p>
          </div>

          <div className="welcome-icon">🎓</div>
        </section>

        <section className="student-stats">
          <div className="stat-card">
            <span>Eligible Offers</span>
            <strong>{statsLoading ? "..." : offers.length}</strong>
            <small>Opportunities available to you</small>
          </div>

          <div className="stat-card">
            <span>Applications Submitted</span>
            <strong>{statsLoading ? "..." : applications.length}</strong>
            <small>Your submitted applications</small>
          </div>

          <div className="stat-card">
            <span>Current CGPA</span>
            <strong>{user?.cgpa ?? "—"}</strong>
            <small>Your academic performance</small>
          </div>
        </section>

        <section className="student-section">
          <h2>My Academic Profile</h2>

          <div className="profile-grid">
            <div className="profile-card">
              <span>Full Name</span>
              <strong>{fullName || "—"}</strong>
            </div>

            <div className="profile-card">
              <span>Roll Number</span>
              <strong>{user?.rollNumber ?? "—"}</strong>
            </div>

            <div className="profile-card">
              <span>Email</span>
              <strong>{user?.email ?? "—"}</strong>
            </div>

            <div className="profile-card">
              <span>CGPA</span>
              <strong>{user?.cgpa ?? "—"}</strong>
            </div>

            <div className="profile-card">
              <span>Domain</span>
              <strong>{user?.domain ?? "—"}</strong>
            </div>

            <div className="profile-card">
              <span>Specialisation</span>
              <strong>{user?.specialisation ?? "—"}</strong>
            </div>

            <div className="profile-card">
              <span>Graduation Year</span>
              <strong>{user?.graduationYear ?? "—"}</strong>
            </div>
          </div>
        </section>
      </main>
    </div>
  );
}
