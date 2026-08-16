import useAsyncData from '../../hooks/useAsyncData.js'
import { apiGet } from '../../api/client.js'
import { Pie, Bar, Line } from 'react-chartjs-2'
import '../../charts.js'
import Spinner from '../../components/Spinner.jsx'

const PALETTE = ['#3b82f6', '#8b5cf6', '#22c55e', '#f59e0b', '#ef4444', '#06b6d4',
  '#ec4899', '#84cc16', '#f97316', '#64748b']

export default function Analytics() {
  const { data, loading, error } = useAsyncData(() => apiGet('/admin/analytics'))

  if (loading) return <Spinner />
  if (error) return <div className="alert alert-error">{error}</div>

  const categoryChart = {
    labels: Object.keys(data.byCategory),
    datasets: [{
      data: Object.values(data.byCategory),
      backgroundColor: PALETTE
    }]
  }

  const statusChart = {
    labels: Object.keys(data.byStatus),
    datasets: [{
      label: 'Complaints',
      data: Object.values(data.byStatus),
      backgroundColor: PALETTE
    }]
  }

  const monthChart = {
    labels: data.byMonth.map((m) => m.month),
    datasets: [{
      label: 'Complaints per month',
      data: data.byMonth.map((m) => m.count),
      borderColor: '#3b82f6',
      backgroundColor: 'rgba(59, 130, 246, 0.15)',
      fill: true,
      tension: 0.3
    }]
  }

  const deptChart = {
    labels: Object.keys(data.byDepartment),
    datasets: [{
      label: 'Complaints',
      data: Object.values(data.byDepartment),
      backgroundColor: PALETTE
    }]
  }

  const prioChart = {
    labels: Object.keys(data.byPriority),
    datasets: [{
      data: Object.values(data.byPriority),
      backgroundColor: ['#84cc16', '#f59e0b', '#f97316', '#ef4444']
    }]
  }

  return (
    <div>
      <h2 className="page-title">Analytics</h2>

      <div className="card-grid">
        <div className="stat-card blue"><strong>{data.totalComplaints}</strong><span>Total Complaints</span></div>
        <div className="stat-card green"><strong>{data.averageRating.toFixed(2)} / 5</strong><span>Average Rating</span></div>
        <div className="stat-card purple"><strong>{(data.resolutionRate * 100).toFixed(1)}%</strong><span>Resolution Rate</span></div>
      </div>

      <div className="grid-2">
        <div className="card"><h3>By Category</h3><div className="chart-wrap"><Pie data={categoryChart} /></div></div>
        <div className="card"><h3>By Status</h3><div className="chart-wrap"><Bar data={statusChart} /></div></div>
        <div className="card"><h3>By Priority</h3><div className="chart-wrap"><Pie data={prioChart} /></div></div>
        <div className="card"><h3>By Department</h3><div className="chart-wrap"><Bar data={deptChart} /></div></div>
        <div className="card full"><h3>Monthly Trend (this year)</h3><div className="chart-wrap"><Line data={monthChart} /></div></div>
      </div>
    </div>
  )
}
