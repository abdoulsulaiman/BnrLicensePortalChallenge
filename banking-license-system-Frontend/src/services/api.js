const BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api/v1'

function getToken() {
  return localStorage.getItem('bnr_token')
}

async function request(method, path, body, isFormData = false) {
  const headers = {}
  const token = getToken()
  if (token) headers['Authorization'] = `Bearer ${token}`
  if (!isFormData && body) headers['Content-Type'] = 'application/json'

  const res = await fetch(`${BASE_URL}${path}`, {
    method,
    headers,
    body: isFormData ? body : (body ? JSON.stringify(body) : undefined),
  })

  if (res.status === 401) {
    localStorage.removeItem('bnr_token')
    localStorage.removeItem('bnr_user')
    window.location.href = '/login'
    return
  }

  const text = await res.text()
  const data = text ? JSON.parse(text) : null

  if (!res.ok) {
    throw new Error(data?.message || data?.error || 'Request failed')
  }

  return data
}

export const api = {
  // Auth
  login: (email, password) =>
    request('POST', '/auth/login', { email, password }),

  // Users
  getMe: () => request('GET', '/users/me'),
  getUsers: () => request('GET', '/users'),
  getUser: (id) => request('GET', `/users/${id}`),
  updateUserRole: (id, role) => request('PATCH', `/users/${id}/role`, { role }),

  // Institutions
  registerInstitution: (data) => request('POST', '/institutions', data),
  getInstitutions: () => request('GET', '/institutions'),
  getInstitution: (id) => request('GET', `/institutions/${id}`),

  // Applications
  createApplication: (data) => request('POST', '/applications', data),
  getApplications: () => request('GET', '/applications'),
  getApplication: (id) => request('GET', `/applications/${id}`),
  submitApplication: (id) => request('PATCH', `/applications/${id}/submit`),
  reviewApplication: (id, comments) =>
    request('PATCH', `/applications/${id}/review`, { comments }),
  approveApplication: (id) => request('PATCH', `/applications/${id}/approve`),
  rejectApplication: (id, comments) =>
    request('PATCH', `/applications/${id}/reject`, { comments }),

  // Audit trail
  getAuditTrail: () => request('GET', '/audit-trail'),

  // Documents
  getApplicationDocuments: (id) =>
    request('GET', `/applications/${id}/documents`),
  uploadDocument: (applicationId, file, documentType) => {
    const formData = new FormData()
    formData.append('file', file)
    return request(
      'POST',
      `/applications/${applicationId}/documents?documentType=${documentType}`,
      formData,
      true
    )
  },
}
