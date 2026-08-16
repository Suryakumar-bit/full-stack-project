import { useState } from 'react'
import { Link } from 'react-router-dom'
import useAsyncData from '../../hooks/useAsyncData.js'
import { apiGet } from '../../api/client.js'
import Spinner from '../../components/Spinner.jsx'
import Pagination from '../../components/Pagination.jsx'
import StatusBadge from '../../components/StatusBadge.jsx'
import PriorityBadge from '../../components/PriorityBadge.jsx'
import { formatDate } from '../../utils.js'

const STATUSES = ['', 'SUBMITTED', 'ASSIGNED', 'IN_PROGRESS', 'RESOLVED', 'CLOSED']
const PRIORITIES = ['', 'LOW', 'MEDIUM', 'HIGH', 'URGENT']

export default function StaffComplaints() {
  const [status, setStatus] = useState('')
  const [priority, setPriority] = useState('')
  const [page, setPage] = useState(0)

  const { data, loading, error } = useAsyncData(
    () => apiGet('/staff/complaints', { status, priority, page, size: 10 }),
    [status, priority, page]
  )

  return (
    <div>
      <h2 className="page-title">Assigned Complaints</h2>

      <div className="filter-bar">
        <select value={status} onChange={(e) => { setStatus(e.target.value); setPage(0) }}>
          {STATUSES.map((s) => <option key={s} value={s}>{s || 'All statuses'}</option>)}
        </select>
        <select value={priority} onChange={(e) => { setPriority(e.target.value); setPage(0) }}>
          {PRIORITIES.map((p) => <option key={p} value={p}>{p || 'All priorities'}</option>)}
        </select>
      </div>

      {loading ? <Spinner /> : error ? <div className="alert alert-error">{error}</div> : (
        <div className="card">
          {data.content.length === 0 ? (
            <p className="muted">No complaints assigned to you.</p>
          ) : (
            <table className="table">
              <thead>
                <tr><th>ID</th><th>Title</th><th>Student</th><th>Status</th><th>Priority</th><th>Created</th></tr>
              </thead>
              <tbody>
                {data.content.map((c) => (
                  <tr key={c.id}>
                    <td><Link to={`/staff/complaints/${c.id}`} className="link">{c.complaintNo}</Link></td>
                    <td>{c.title}</td>
                    <td>{c.studentName}</td>
                    <td><StatusBadge status={c.status} /></td>
                    <td><PriorityBadge priority={c.priority} /></td>
                    <td>{formatDate(c.createdAt)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
          <Pagination page={page} totalPages={data.totalPages} onChange={setPage} />
        </div>
      )}
    </div>
  )
}
