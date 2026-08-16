import { useState } from 'react'
import { useNavigate, Link, useLocation } from 'react-router-dom'
import { useAuth } from '../context/AuthContext.jsx'

const HOME = { ADMIN: '/admin/dashboard', STAFF: '/staff/dashboard', STUDENT: '/student/dashboard' }

export default function Login() {
  const { login } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const [form, setForm] = useState({ email: '', password: '' })
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  async function handleSubmit(e) {
    e.preventDefault()
    setError('')
    setLoading(true)
    try {
      const data = await login(form.email, form.password)
      navigate(location.state?.from?.pathname || HOME[data.role])
    } catch (err) {
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="auth-page">
      <div className="auth-card">
        <div className="auth-logo">🏫</div>
        <h1>Smart Campus</h1>
        <p className="muted">Complaint & Service Management System</p>
        {error && <div className="alert alert-error">{error}</div>}
        <form onSubmit={handleSubmit}>
          <label>Email</label>
          <input type="email" required value={form.email} autoComplete="email"
                 onChange={(e) => setForm({ ...form, email: e.target.value })} />
          <label>Password</label>
          <input type="password" required value={form.password} autoComplete="current-password"
                 onChange={(e) => setForm({ ...form, password: e.target.value })} />
          <button className="btn btn-primary btn-block" disabled={loading}>
            {loading ? 'Logging in…' : 'Login'}
          </button>
        </form>
        <p className="muted center">
          New student? <Link to="/register">Register here</Link>
        </p>
        <div className="demo-box">
          <strong>Demo accounts</strong>
          <div>admin@campus.edu / Admin@123</div>
          <div>staff.sharma@campus.edu / Staff@123</div>
          <div>student.kumar@campus.edu / Student@123</div>
        </div>
      </div>
    </div>
  )
}
