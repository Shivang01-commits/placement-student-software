import { createContext, useContext, useEffect, useState } from "react";
import http from "../api/http";
import { loginWithGoogle, logout as logoutApi } from "../api/authApi";

// Create a context to share authentication information.
const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [role, setRole] = useState(null);
  const [loading, setLoading] = useState(true);

  // Check which type of user is currently logged in.
  async function loadCurrentUser() {
    try {
      // First check whether the logged-in user is a student.
      const response = await http.get("/api/students/me");

      setUser(response.data);
      setRole("STUDENT");
    } catch (studentError) {
      try {
        // If not a student, check whether the user is an admin.
        const response = await http.get("/api/admin/me");

        setUser(response.data);
        setRole("ADMIN");
      } catch (adminError) {
        setUser(null);
        setRole(null);
      }
    }

    setLoading(false);
  }

  // Check authentication when the application first loads.
  useEffect(() => {
    loadCurrentUser();
  }, []);

  // Logout the current user.
  async function handleLogout() {
    try {
      await logoutApi();
    } finally {
      setUser(null);
      setRole(null);
    }
  }

  const value = {
    user,
    role,
    loading,
    login: loginWithGoogle,
    logout: handleLogout,
    refreshUser: loadCurrentUser,
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

// Custom hook to access authentication information.
export function useAuth() {
  return useContext(AuthContext);
}
