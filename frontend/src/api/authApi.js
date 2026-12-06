import http from "./http";

// Start Google OAuth login.
export function loginWithGoogle() {
  window.location.href = "http://localhost:8080/oauth2/authorization/google";
}

// Get a new access token using the refresh token cookie.
export function refreshSession() {
  return http.post("/api/auth/refresh");
}

// Log out and clear authentication cookies.
export function logout() {
  return http.post("/api/auth/logout");
}
