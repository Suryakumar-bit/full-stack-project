import useAsyncData from '../../hooks/useAsyncData.js'
import { apiGet, apiPut } from '../../api/client.js'
import Spinner from '../../components/Spinner.jsx'
import { formatDate } from '../../utils.js'

export default function Students() {
  const { data, loading, error, reload } = useAsyncData(() => apiGet('/admin/students'))

  async function toggle(userId) {
    await apiPut(`/admin/students/${userId}/toggle-active`)
    reload()
  }

  if (loading) return <Spinner />
  if (error) return <div className="alert alert-error">{error}</div>

  return (
    <div>
      <h2 className="page-title">Students</h2>
      <div className="card">
        <table className="table">
          <thead>
            <tr><th>Name</th><th>Email</th><th>Student ID</th><th>Department</th><th>Year</th><th>Complaints</th><th>Status</th><th>Action</th></tr>
          </thead>
          <tbody>
            {data.map((s) => (
              <tr key={s.id}>
                <td>{s.name}</td>
                <td>{s.email}</td>
                <td>{s.studentId}</td>
                <td>{s.department || '—'}</td>
                <td>{s.year || '—'}</td>
                <td>{s.complaintsCount}</td>
                <td>
                  <span className={`badge ${s.active ? 'status-resolved' : 'status-closed'}`}>
                    {s.active ? 'Active' : 'Deactivated'}
                  </span>
                </td>
                <td>
                  <button className="btn btn-small" onClick={() => toggle(s.userId)}>
                    {s.active ? 'Deactivate' : 'Activate'}
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  )
}
