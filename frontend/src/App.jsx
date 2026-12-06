import { BrowserRouter, Routes, Route, Navigate } from "react-router-dom";

import { useAuth } from "./auth/AuthContext";
import ProtectedRoute from "./auth/ProtectedRoute";

import Login from "./pages/Login";
import StudentDashboard from "./pages/student/Dashboard";
import AdminDashboard from "./pages/admin/Dashboard";
import EligibleOffers from "./pages/student/EligibleOffers";
import MyApplications from "./pages/student/MyApplications";
import Apply from "./pages/student/Apply";
import AdminLayout from "./components/AdminLayout";

import StudentLayout from "./components/StudentLayout";
import Placements from "./pages/admin/Placements";
import CreatePlacement from "./pages/admin/CreatePlacement";
import EditPlacement from "./pages/admin/EditPlacement";

function App() {
  const { user, role, loading } = useAuth();

  if (loading) return <h2>Loading...</h2>;

  function getDashboard() {
    if (role === "ADMIN") return "/admin/dashboard";
    if (role === "STUDENT") return "/student/dashboard";
    return "/login";
  }

  return (
    <BrowserRouter>
      <Routes>
        <Route
          path="/login"
          element={user ? <Navigate to={getDashboard()} replace /> : <Login />}
        />

        {/* All student pages share the same sidebar */}
        <Route
          path="/student"
          element={
            <ProtectedRoute allowedRole="STUDENT">
              <StudentLayout />
            </ProtectedRoute>
          }
        >
          <Route path="dashboard" element={<StudentDashboard />} />
          <Route path="offers" element={<EligibleOffers />} />
          <Route path="applications" element={<MyApplications />} />
          <Route path="apply/:placementId" element={<Apply />} />
        </Route>

        {/* Admin portal */}
        <Route
          path="/admin"
          element={
            <ProtectedRoute allowedRole="ADMIN">
              <AdminLayout />
            </ProtectedRoute>
          }
        >
          <Route path="dashboard" element={<AdminDashboard />} />
          <Route path="placements" element={<Placements />} />
          <Route path="placements/create" element={<CreatePlacement />} />
          <Route
            path="placements/edit/:placementId"
            element={<EditPlacement />}
          />
        </Route>

        <Route
          path="*"
          element={<Navigate to={user ? getDashboard() : "/login"} replace />}
        />
      </Routes>
    </BrowserRouter>
  );
}

export default App;
