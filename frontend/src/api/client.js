const API_BASE = import.meta.env.VITE_API_BASE || '/api'

function getToken() {
  return localStorage.getItem('token')
}

function redirectToLogin() {
  localStorage.removeItem('token')
  localStorage.removeItem('user')
  if (window.location.pathname !== '/login') {
    window.location.href = '/login'
  }
}

/**
 * Small fetch wrapper: attaches the JWT, serializes JSON/multipart,
 * and normalizes errors coming from the backend's ApiError envelope.
 */
export async function api(path, { method = 'GET', body, formData, params } = {}) {
  const headers = {}
  const token = getToken()
  if (token) headers.Authorization = `Bearer ${token}`
  if (body && !formData) headers['Content-Type'] = 'application/json'

  let url = API_BASE + path
  if (params) {
    const qs = new URLSearchParams()
    Object.entries(params).forEach(([k, v]) => {
      if (v !== undefined && v !== null && v !== '') qs.set(k, v)
    })
    const q = qs.toString()
    if (q) url += '?' + q
  }

  const res = await fetch(url, {
    method,
    headers,
    body: formData || (body ? JSON.stringify(body) : undefined)
  })

  const contentType = res.headers.get('content-type') || ''
  const data = contentType.includes('application/json') ? await res.json() : await res.text()

  if (!res.ok) {
    if (res.status === 401) redirectToLogin()
    const err = new Error((data && data.message) || 'Request failed')
    err.status = res.status
    err.fieldErrors = data && data.fieldErrors
    throw err
  }
  return data
}

export const apiGet = (path, params) => api(path, { params })
export const apiPost = (path, body) => api(path, { method: 'POST', body })
export const apiPut = (path, body) => api(path, { method: 'PUT', body })
export const apiDelete = (path) => api(path, { method: 'DELETE' })
export const apiPostForm = (path, formData) => api(path, { method: 'POST', formData })
