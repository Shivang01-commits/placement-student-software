import { createContext, useContext, useEffect, useRef, useState } from "react";
import http from "../api/http";
import { loginWithGoogle, logout as logoutApi } from "../api/authApi";

// Create a context to share authentication information.
const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [role, setRole] = useState(null);
  const [loading, setLoading] = useState(true);

  // Lets every open tab know when the shared login cookies change.
  const channelRef = useRef(null);

  // Check which type of user is currently logged in.
  // A silent check (used when another tab changed the session) does not
  // show the loading screen, so forms in this tab are not thrown away.
  async function loadCurrentUser(silent = false) {
    if (!silent) setLoading(true);

    try {
      let nextUser;
      let nextRole;

      try {
        // First check whether the logged-in user is a student.
        const response = await http.get("/api/students/me");
        nextUser = response.data;
        nextRole = "STUDENT";
      } catch (studentError) {
        // Only try the admin profile if the student request was not
        // an authentication failure.
        if (studentError.response?.status === 401) {
          throw studentError;
        }

        // If not a student, check whether the user is an admin.
        const response = await http.get("/api/admin/me");
        nextUser = response.data;
        nextRole = "ADMIN";
      }

      // Keep the same object when nothing changed to avoid re-renders.
      setUser((previous) =>
        JSON.stringify(previous) === JSON.stringify(nextUser)
          ? previous
          : nextUser,
      );
      setRole(nextRole);

      if (!silent) channelRef.current?.postMessage("session-changed");
    } catch (error) {
      // A silent check only logs out on a real authentication failure,
      // not on a temporary network problem.
      if (!silent || error.response?.status === 401) {
        setUser(null);
        setRole(null);
      }
    } finally {
      if (!silent) setLoading(false);
    }
  }

  // Check authentication when the application first loads.
  useEffect(() => {
    loadCurrentUser();
  }, []);

  // Keep this tab in step with the cookies shared by all tabs.
  useEffect(() => {
    const channel =
      "BroadcastChannel" in window ? new BroadcastChannel("auth") : null;

    channelRef.current = channel;

    if (channel) {
      channel.onmessage = () => loadCurrentUser(true);
    }

    const handleFocus = () => loadCurrentUser(true);
    const handleExpired = () => {
      setUser(null);
      setRole(null);
    };

    window.addEventListener("focus", handleFocus);
    window.addEventListener("auth:expired", handleExpired);

    return () => {
      window.removeEventListener("focus", handleFocus);
      window.removeEventListener("auth:expired", handleExpired);
      channel?.close();
      channelRef.current = null;
    };
  }, []);

  // Logout the current user.
  async function handleLogout() {
    try {
      await logoutApi();
    } finally {
      setUser(null);
      setRole(null);
      channelRef.current?.postMessage("session-changed");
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
