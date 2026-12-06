import { NavLink, Outlet } from "react-router-dom";
import "./StudentLayout.css";
import { useAuth } from "../auth/AuthContext";
function StudentLayout() {
  const { logout } = useAuth();
  return (
    <div className="student-layout">
      {/* Sidebar stays visible across student pages */}
      <aside className="student-shell-sidebar">
        <h2 className="sidebar-logo">Academic ERP</h2>

        <p className="sidebar-heading">MAIN MENU</p>

        <nav className="sidebar-nav">
          <NavLink to="/student/dashboard">▦ Dashboard</NavLink>

          <NavLink to="/student/offers">◈ Eligible Offers</NavLink>

          <NavLink to="/student/applications">▤ My Applications</NavLink>
        </nav>

        <button className="student-shell-logout" onClick={logout}>
          ↪ Sign Out
        </button>
      </aside>

      {/* React Router renders the selected page here */}
      <main className="student-shell-main">
        <Outlet />
      </main>
    </div>
  );
}

export default StudentLayout;
