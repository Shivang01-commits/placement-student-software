import axios from "axios";

const http = axios.create({
  baseURL: "http://localhost:8080",
  withCredentials: true,
});

// Fetch and attach the CSRF token for requests that modify data.
http.interceptors.request.use(async (config) => {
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

export default http;
