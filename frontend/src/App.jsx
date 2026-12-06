import { BrowserRouter, Routes, Route, Navigate } from "react-router-dom";

import { useAuth } from "./auth/AuthContext";
import ProtectedRoute from "./auth/ProtectedRoute";

import Login from "./pages/Login";
import StudentDashboard from "./pages/student/Dashboard";
import AdminDashboard from "./pages/admin/Dashboard";
import EligibleOffers from "./pages/student/EligibleOffers";

function App() {
  const { user, role, loading } = useAuth();

  if (loading) {
    return <h2>Loading...</h2>;
  }

  // Decide where the logged-in user should go.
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

        <Route
          path="/student/dashboard"
          element={
            <ProtectedRoute allowedRole="STUDENT">
              <StudentDashboard />
            </ProtectedRoute>
          }
        />

        <Route
          path="/admin/dashboard"
          element={
            <ProtectedRoute allowedRole="ADMIN">
              <AdminDashboard />
            </ProtectedRoute>
          }
        />

        <Route
          path="/student/offers"
          element={
            <ProtectedRoute allowedRole="STUDENT">
              <EligibleOffers />
            </ProtectedRoute>
          }
        />

        <Route
          path="*"
          element={<Navigate to={user ? getDashboard() : "/login"} replace />}
        />
      </Routes>
    </BrowserRouter>
  );
}

export default App;
