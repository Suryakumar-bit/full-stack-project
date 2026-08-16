import { useState } from 'react'
import { useNavigate, Link } from 'react-router-dom'
import { useAuth } from '../context/AuthContext.jsx'

export default function Register() {
  const { register } = useAuth()
  const navigate = useNavigate()
  const [form, setForm] = useState({
    name: '', email: '', phone: '', password: '',
    studentId: '', department: '', year: ''
  })
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  function set(field) {
    return (e) => setForm({ ...form, [field]: e.target.value })
  }

  async function handleSubmit(e) {
    e.preventDefault()
    setError('')
    setLoading(true)
    try {
      await register(form)
      navigate('/student/dashboard')
    } catch (err) {
      setError(err.fieldErrors ? Object.entries(err.fieldErrors).map(([k, v]) => v).join(', ') : err.message)
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="auth-page">
      <div className="auth-card wide">
        <div className="auth-logo">🏫</div>
        <h1>Student Registration</h1>
        <p className="muted">Create your student account</p>
        {error && <div className="alert alert-error">{error}</div>}
        <form onSubmit={handleSubmit} className="grid-form">
          <div>
            <label>Full name</label>
            <input required value={form.name} onChange={set('name')} />
          </div>
          <div>
            <label>Email</label>
            <input type="email" required value={form.email} onChange={set('email')} />
          </div>
          <div>
            <label>Phone</label>
            <input value={form.phone} onChange={set('phone')} />
          </div>
          <div>
            <label>Student ID</label>
            <input required value={form.studentId} onChange={set('studentId')} />
          </div>
          <div>
            <label>Department</label>
            <input value={form.department} onChange={set('department')} />
          </div>
          <div>
            <label>Year</label>
            <input placeholder="e.g. 3rd Year" value={form.year} onChange={set('year')} />
          </div>
          <div className="full">
            <label>Password (min 6 chars)</label>
            <input type="password" required value={form.password} onChange={set('password')} />
          </div>
          <div className="full">
            <button className="btn btn-primary btn-block" disabled={loading}>
              {loading ? 'Registering…' : 'Register'}
            </button>
          </div>
        </form>
        <p className="muted center">Already have an account? <Link to="/login">Login</Link></p>
      </div>
    </div>
  )
}
