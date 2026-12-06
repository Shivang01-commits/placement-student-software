import { NavLink, Outlet } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";
import "./AdminLayout.css";

export default function AdminLayout() {
  const { user, logout } = useAuth();

  return (
    <div className="admin-layout">
      <aside className="admin-sidebar">
        <div className="admin-brand">
          <div className="admin-brand-icon">A</div>
          <div>
            <h2>Academic ERP</h2>
            <span>PLACEMENT PORTAL</span>
          </div>
        </div>

        <p className="admin-nav-heading">WORKSPACE</p>

        <nav className="admin-nav">
          <NavLink to="/admin/dashboard">
            <span>▦</span> Dashboard
          </NavLink>

          <NavLink to="/admin/placements">
            <span>▤</span> Manage Placements
          </NavLink>

          <NavLink to="/admin/placements/create">
            <span>＋</span> Create Placement
          </NavLink>
        </nav>

        <div className="admin-sidebar-bottom">
          <div className="admin-user">
            <div className="admin-user-avatar">
              {user?.firstName?.charAt(0) || "A"}
            </div>
            <div className="admin-user-info">
              <strong>
                {user?.firstName || "Admin"} {user?.lastName || ""}
              </strong>
              <span>Administrator</span>
            </div>
          </div>

          <button className="admin-logout" onClick={logout}>
            ↪ Sign Out
          </button>
        </div>
      </aside>

      <main className="admin-main">
        <header className="admin-topbar">
          <div>
            <span>Placement Management</span>
          </div>
          <div className="admin-topbar-user">{user?.email}</div>
        </header>

        <div className="admin-content">
          <Outlet />
        </div>
      </main>
    </div>
  );
}
