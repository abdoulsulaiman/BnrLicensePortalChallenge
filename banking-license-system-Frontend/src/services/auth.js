// ─── User helpers ────────────────────────────────────────────────────────────

export function getCurrentUser() {
  const raw = localStorage.getItem('bnr_user')
  return raw ? JSON.parse(raw) : null
}

export function getCurrentRole() {
  const user = getCurrentUser()
  return user?.role || user?.userRole || null
}

export function hasRole(...roles) {
  return roles.includes(getCurrentRole())
}

export function isAuthenticated() {
  return !!localStorage.getItem('bnr_token') && !!getCurrentRole()
}

// ─── Role constants ───────────────────────────────────────────────────────────

export const ROLES = {
  ADMIN:              'ADMIN',
  REVIEWER:           'REVIEWER',
  APPROVER:           'APPROVER',
  APPLICANT:          'APPLICANT',
  COMPLIANCE_OFFICER: 'COMPLIANCE_OFFICER',
}

// ─── What each role can SEE (route-level access) ─────────────────────────────

export const ROLE_ACCESS = {
  ADMIN:              ['dashboard', 'institutions', 'users', 'applications', 'ApplicationDetail', 'workflow-history', 'documents', 'compliance-reviews', 'audit-logs'],
  REVIEWER:           ['dashboard', 'applications', 'ApplicationDetail', 'workflow-history', 'documents', 'compliance-reviews', 'audit-logs'],
  APPROVER:           ['dashboard', 'applications', 'ApplicationDetail', 'workflow-history', 'documents', 'compliance-reviews', 'audit-logs'],
  COMPLIANCE_OFFICER: ['dashboard', 'applications', 'ApplicationDetail', 'compliance-reviews', 'audit-logs'],
  APPLICANT:          ['dashboard', 'applications', 'ApplicationDetail', 'documents'],
}

export function canAccess(routeName) {
  const role = getCurrentRole()
  if (!role) return false
  return (ROLE_ACCESS[role] || []).includes(routeName)
}

// ─── What each role can DO (action-level permissions) ────────────────────────
//     These mirror the backend permission checks — the UI hides what the API
//     would reject, preventing confusing error states for the user.

// These mirror the backend exactly:
// - permission names match application.properties values
// - role assignments match DataSeeder role_permission mappings
export const PERMISSIONS = {
  // createApplication + submitApplication both check CREATE_APPLICATION on backend
  CREATE_APPLICATION:         ['ADMIN', 'APPLICANT'],
  // reviewApplication checks SUBMIT_APPLICATION_REVIEW on backend
  SUBMIT_APPLICATION_REVIEW:  ['ADMIN', 'REVIEWER'],
  // approveApplication checks APPROVE_APPLICATION on backend
  APPROVE_APPLICATION:        ['ADMIN', 'APPROVER'],
  // rejectApplication checks APPROVE_APPLICATION on backend (same permission)
  REJECT_APPLICATION:         ['ADMIN', 'APPROVER'],

  // Frontend-only gates (no backend check, but UI should still hide them)
  UPLOAD_DOCUMENT:            ['ADMIN', 'APPLICANT'],
  MANAGE_COMPLIANCE:          ['ADMIN', 'REVIEWER', 'APPROVER', 'COMPLIANCE_OFFICER'],
  EXPORT_AUDIT_LOGS:          ['ADMIN', 'COMPLIANCE_OFFICER'],
  MANAGE_USERS:               ['ADMIN'],
  MANAGE_INSTITUTIONS:        ['ADMIN'],
}

export function hasPermission(action) {
  const role = getCurrentRole()
  if (!role) return false
  return (PERMISSIONS[action] || []).includes(role)
}

// ─── Where each role lands after login ───────────────────────────────────────
//     REVIEWER and APPROVER go straight to their action queue.
//     Everyone else goes to the dashboard.

export const ROLE_LANDING = {
  ADMIN:              '/dashboard',
  REVIEWER:           '/applications',
  APPROVER:           '/applications',
  COMPLIANCE_OFFICER: '/dashboard',
  APPLICANT:          '/dashboard',
}

export function getRedirectAfterLogin() {
  const role = getCurrentRole()
  return ROLE_LANDING[role] || '/dashboard'
}
