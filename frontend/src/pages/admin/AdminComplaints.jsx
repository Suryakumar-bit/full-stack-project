import { useEffect, useState } from 'react'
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

export default function AdminComplaints() {
  const [filters, setFilters] = useState({ keyword: '', status: '', priority: '', departmentId: '' })
  const [departments, setDepartments] = useState([])
  const [page, setPage] = useState(0)

  useEffect(() => {
    apiGet('/admin/departments').then(setDepartments).catch(() => {})
  }, [])

  const { data, loading, error } = useAsyncData(
    () => apiGet('/admin/complaints', { ...filters, page, size: 10 }),
    [filters.keyword, filters.status, filters.priority, filters.departmentId, page]
  )

  function setFilter(key, value) {
    setFilters({ ...filters, [key]: value })
    setPage(0)
  }

  return (
    <div>
      <h2 className="page-title">All Complaints</h2>

      <div className="filter-bar">
        <input placeholder="Search ID or title…" value={filters.keyword}
               onChange={(e) => setFilter('keyword', e.target.value)} />
        <select value={filters.status} onChange={(e) => setFilter('status', e.target.value)}>
          {STATUSES.map((s) => <option key={s} value={s}>{s || 'All statuses'}</option>)}
        </select>
        <select value={filters.priority} onChange={(e) => setFilter('priority', e.target.value)}>
          {PRIORITIES.map((p) => <option key={p} value={p}>{p || 'All priorities'}</option>)}
        </select>
        <select value={filters.departmentId} onChange={(e) => setFilter('departmentId', e.target.value)}>
          <option value="">All departments</option>
          {departments.map((d) => <option key={d.id} value={d.id}>{d.name}</option>)}
        </select>
      </div>

      {loading ? <Spinner /> : error ? <div className="alert alert-error">{error}</div> : (
        <div className="card">
          {data.content.length === 0 ? <p className="muted">No complaints match.</p> : (
            <table className="table">
              <thead>
                <tr><th>ID</th><th>Title</th><th>Student</th><th>Department</th><th>Status</th><th>Priority</th><th>Created</th></tr>
              </thead>
              <tbody>
                {data.content.map((c) => (
                  <tr key={c.id}>
                    <td><Link to={`/admin/complaints/${c.id}`} className="link">{c.complaintNo}</Link></td>
                    <td>{c.title}</td>
                    <td>{c.studentName}</td>
                    <td>{c.department || '—'}</td>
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
