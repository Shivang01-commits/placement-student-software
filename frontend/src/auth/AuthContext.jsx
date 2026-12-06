import { createContext, useContext, useEffect, useState } from "react";
import http from "../api/http";
import {
  loginWithGoogle,
  logout as logoutApi,
  refreshSession,
} from "../api/authApi";

// Create a context to share authentication information.
const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [role, setRole] = useState(null);
  const [loading, setLoading] = useState(true);

  // Make a request and refresh the access token once if it has expired.
  async function getProfileWithRefresh(url) {
    try {
      return await http.get(url);
    } catch (error) {
      if (error.response?.status !== 401) {
        throw error;
      }

      // Ask the backend to rotate the refresh token and issue new cookies.
      await refreshSession();

      // Retry the original request with the new access token.
      return await http.get(url);
    }
  }

  // Check which type of user is currently logged in.
  async function loadCurrentUser() {
    setLoading(true);

    try {
      // First check whether the logged-in user is a student.
      try {
        const response = await getProfileWithRefresh("/api/students/me");

        setUser(response.data);
        setRole("STUDENT");
        return;
      } catch (studentError) {
        // Only try the admin profile if the student request was not
        // an authentication failure.
        if (studentError.response?.status === 401) {
          throw studentError;
        }
      }

      // If not a student, check whether the user is an admin.
      const response = await getProfileWithRefresh("/api/admin/me");

      setUser(response.data);
      setRole("ADMIN");
    } catch (error) {
      setUser(null);
      setRole(null);
    } finally {
      setLoading(false);
    }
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
