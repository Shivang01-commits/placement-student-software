import http from "./http";

// Fetch the logged-in admin's profile.
export function getAdminProfile() {
  return http.get("/api/admin/me");
}

// Fetch all placement offers.
export function getAllPlacements() {
  return http.get("/api/admin/placements");
}

// Fetch dropdown options for placement forms.
export function getAdminLookups() {
  return http.get("/api/admin/lookups");
}

// Fetch applicants for a placement.
export function getPlacementApplicants(placementId) {
  return http.get(`/api/admin/placements/${placementId}/applicants`);
}

export function createPlacement(placementData) {
  return http.post("/api/admin/placements", placementData);
}

export function updatePlacement(placementId, placementData) {
  return http.put(`/api/admin/placements/${placementId}`, placementData);
}

export function updatePlacementStatus(placementId, status) {
  return http.patch(`/api/admin/placements/${placementId}/status`, {
    status,
  });
}
