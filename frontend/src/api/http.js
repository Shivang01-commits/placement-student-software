import axios from "axios";

const http = axios.create({
  baseURL: "http://localhost:8080",
  withCredentials: true,
});

// Remember when each request was sent, and fetch a CSRF token for writes.
http.interceptors.request.use(async (config) => {
  config._sentAt = Date.now();

  const method = config.method?.toLowerCase() ?? "";

  const requiresCsrf = ["post", "put", "patch", "delete"].includes(method);

  if (requiresCsrf) {
    // Ask the backend to provide a CSRF token.
    await http.get("/api/csrf");

    // Read the CSRF cookie.
    const csrfCookie = document.cookie
      .split("; ")
      .find((cookie) => cookie.startsWith("XSRF-TOKEN="));

    if (csrfCookie) {
      const csrfToken = decodeURIComponent(csrfCookie.split("=")[1]);

      config.headers["X-XSRF-TOKEN"] = csrfToken;
    }
  }

  return config;
});

// The backend rotates the refresh token, so a refresh token can be used once.
// Cookies are shared by every tab, therefore refreshes must be serialised
// across tabs too, not only inside this tab.
const LAST_REFRESH_KEY = "auth:lastRefreshAt";
let refreshPromise = null;

async function refreshSession(sentAt) {
  const run = async () => {
    // Another tab may already have refreshed after this request was sent.
    // The cookies are then fresh, so just retry the request.
    const lastRefresh = Number(localStorage.getItem(LAST_REFRESH_KEY) || 0);
    if (lastRefresh > sentAt) return;

    await http.post("/api/auth/refresh");
    localStorage.setItem(LAST_REFRESH_KEY, String(Date.now()));
  };

  // Web Locks makes tabs take turns; fall back to a plain call if missing.
  return navigator.locks ? navigator.locks.request("auth-refresh", run) : run();
}

// Share one refresh between all requests of this tab.
function refreshOnce(sentAt) {
  if (!refreshPromise) {
    refreshPromise = refreshSession(sentAt).finally(() => {
      refreshPromise = null;
    });
  }
  return refreshPromise;
}

// When any request fails with 401, refresh the tokens once and retry it.
http.interceptors.response.use(
  (response) => response,
  async (error) => {
    const original = error.config;
    const status = error.response?.status;

    // Never retry auth endpoints, and never retry the same request twice.
    if (
      status !== 401 ||
      !original ||
      original._retried ||
      original.url?.startsWith("/api/auth/")
    ) {
      return Promise.reject(error);
    }

    original._retried = true;

    try {
      await refreshOnce(original._sentAt ?? 0);
    } catch {
      // Refresh token is expired or revoked: the user must log in again.
      window.dispatchEvent(new Event("auth:expired"));
      return Promise.reject(error);
    }

    return http(original);
  },
);

export default http;
