import useAsyncData from '../../hooks/useAsyncData.js'
import { apiGet } from '../../api/client.js'
import Spinner from '../../components/Spinner.jsx'

export default function StudentProfile() {
  const { data, loading, error } = useAsyncData(() => apiGet('/student/profile'))

  if (loading) return <Spinner />
  if (error) return <div className="alert alert-error">{error}</div>

  const rows = [
    ['Name', data.name],
    ['Email', data.email],
    ['Phone', data.phone || '—'],
    ['Student ID', data.studentId || '—'],
    ['Department', data.department || '—'],
    ['Year', data.year || '—'],
    ['Joined', new Date(data.createdAt).toLocaleDateString()]
  ]

  return (
    <div>
      <h2 className="page-title">My Profile</h2>
      <div className="card">
        <div className="avatar-large">{data.name?.[0]?.toUpperCase()}</div>
        <div className="meta-grid">
          {rows.map(([k, v]) => (
            <div key={k}><strong>{k}</strong><span>{v}</span></div>
          ))}
        </div>
      </div>
    </div>
  )
}
