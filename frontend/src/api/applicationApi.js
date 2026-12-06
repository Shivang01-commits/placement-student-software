import http from "./http";

// Submit a placement application with CV and About section.
export function submitApplication(studentId, placementId, cv, about) {
  const formData = new FormData();

  formData.append("cv", cv);

  if (about) {
    formData.append("about", about);
  }

  return http.post(`/api/applications/${studentId}/${placementId}`, formData);
}
