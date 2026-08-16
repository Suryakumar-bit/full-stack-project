const LABELS = {
  SUBMITTED: 'Submitted',
  ASSIGNED: 'Assigned',
  IN_PROGRESS: 'In Progress',
  RESOLVED: 'Resolved',
  CLOSED: 'Closed'
}

export default function StatusBadge({ status }) {
  return <span className={`badge status-${status?.toLowerCase().replace('_', '-')}`}>
    {LABELS[status] || status}
  </span>
}
