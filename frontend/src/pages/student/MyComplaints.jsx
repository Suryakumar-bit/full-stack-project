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

export default function MyComplaints() {
  const [status, setStatus] = useState('')
  const [priority, setPriority] = useState('')
  const [page, setPage] = useState(0)

  const { data, loading, error, reload } = useAsyncData(
    () => apiGet('/complaints/my', { status, priority, page, size: 10 }),
    [status, priority, page]
  )

  return (
    <div>
      <div className="row-between">
        <h2 className="page-title">My Complaints</h2>
        <Link to="/student/complaints/new" className="btn btn-primary">+ New Complaint</Link>
      </div>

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
            <p className="muted">No complaints found.</p>
          ) : (
            <table className="table">
              <thead>
                <tr><th>ID</th><th>Title</th><th>Status</th><th>Priority</th><th>Location</th><th>Created</th></tr>
              </thead>
              <tbody>
                {data.content.map((c) => (
                  <tr key={c.id}>
                    <td><Link to={`/student/complaints/${c.id}`} className="link">{c.complaintNo}</Link></td>
                    <td>{c.title}</td>
                    <td><StatusBadge status={c.status} /></td>
                    <td><PriorityBadge priority={c.priority} /></td>
                    <td>{c.location}</td>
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
