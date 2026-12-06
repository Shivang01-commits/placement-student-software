import http from "./http";

// Fetch the currently logged-in student's profile.
export function getStudentProfile() {
  return http.get("/api/students/me");
}

// Fetch placement offers for which the student is eligible.
export function getEligibleOffers(studentId) {
  return http.get(`/api/students/${studentId}/eligible-offers`);
}

// Fetch the student's application history.
export function getApplicationHistory(studentId) {
  return http.get(`/api/applications/student/${studentId}`);
}
