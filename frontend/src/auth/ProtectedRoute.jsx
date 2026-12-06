import { Navigate } from "react-router-dom";
import { useAuth } from "./AuthContext";

function ProtectedRoute({ allowedRole, children }) {
  const { user, role, loading } = useAuth();

  // Wait until authentication check is complete.
  if (loading) {
    return <p>Loading...</p>;
  }

  // If nobody is logged in, redirect to login.
  if (!user) {
    return <Navigate to="/login" replace />;
  }

  if (role !== allowedRole) {
    return (
      <Navigate
        to={role === "ADMIN" ? "/admin/dashboard" : "/student/dashboard"}
        replace
      />
    );
  }

  return children;
}

export default ProtectedRoute;
