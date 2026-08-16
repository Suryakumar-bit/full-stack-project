import { Link } from 'react-router-dom'
import useAsyncData from '../../hooks/useAsyncData.js'
import { apiGet } from '../../api/client.js'
import { Pie } from 'react-chartjs-2'
import '../../charts.js'
import Spinner from '../../components/Spinner.jsx'
import StatusBadge from '../../components/StatusBadge.jsx'
import PriorityBadge from '../../components/PriorityBadge.jsx'
import { formatDate } from '../../utils.js'

export default function StaffDashboard() {
  const { data, loading, error } = useAsyncData(() => apiGet('/staff/dashboard'))

  if (loading) return <Spinner />
  if (error) return <div className="alert alert-error">{error}</div>

  const cards = [
    { label: 'Assigned', value: data.total, cls: 'blue' },
    { label: 'Pending', value: data.pending, cls: 'amber' },
    { label: 'In Progress', value: data.inProgress, cls: 'purple' },
    { label: 'Resolved', value: data.resolved, cls: 'green' }
  ]

  const statusChart = {
    labels: Object.keys(data.byStatus),
    datasets: [{
      data: Object.values(data.byStatus),
      backgroundColor: ['#f59e0b', '#3b82f6', '#8b5cf6', '#22c55e', '#64748b']
    }]
  }

  return (
    <div>
      <h2 className="page-title">My Workload</h2>
      <div className="card-grid">
        {cards.map((c) => (
          <div key={c.label} className={`stat-card ${c.cls}`}>
            <strong>{c.value}</strong>
            <span>{c.label}</span>
          </div>
        ))}
      </div>

      <div className="grid-2">
        <div className="card">
          <h3>Assigned Complaints by Status</h3>
          <div className="chart-wrap"><Pie data={statusChart} /></div>
        </div>
        <div className="card">
          <div className="row-between">
            <h3>Recent Assignments</h3>
            <Link to="/staff/complaints" className="link">View all</Link>
          </div>
          {data.recent.length === 0
            ? <p className="muted">Nothing assigned to you yet.</p>
            : (
              <table className="table">
                <thead><tr><th>ID</th><th>Title</th><th>Status</th><th>Priority</th></tr></thead>
                <tbody>
                  {data.recent.map((c) => (
                    <tr key={c.id}>
                      <td><Link to={`/staff/complaints/${c.id}`} className="link">{c.complaintNo}</Link></td>
                      <td>{c.title}</td>
                      <td><StatusBadge status={c.status} /></td>
                      <td><PriorityBadge priority={c.priority} /></td>
                    </tr>
                  ))}
                </tbody>
              </table>
            )}
        </div>
      </div>
    </div>
  )
}
