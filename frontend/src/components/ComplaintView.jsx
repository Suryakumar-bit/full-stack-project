import StatusBadge from './StatusBadge.jsx'
import PriorityBadge from './PriorityBadge.jsx'
import { formatDate } from '../utils.js'

/**
 * Presentational complaint detail: info grid, images, status timeline
 * and the comment thread. Action controls live in role pages.
 */
export default function ComplaintView({ complaint }) {
  return (
    <div>
      <div className="row-between">
        <div>
          <span className="complaint-no">{complaint.complaintNo}</span>
          <h2 className="page-title">{complaint.title}</h2>
        </div>
        <div className="row-gap">
          <StatusBadge status={complaint.status} />
          <PriorityBadge priority={complaint.priority} />
        </div>
      </div>

      {complaint.resolutionNotes && (
        <div className="alert alert-success">
          <strong>Resolution:</strong> {complaint.resolutionNotes}
        </div>
      )}

      <div className="card">
        <h3>Details</h3>
        <div className="meta-grid">
          <div><strong>Category</strong><span>{complaint.category || '—'}</span></div>
          <div><strong>Department</strong><span>{complaint.department || 'Not assigned'}</span></div>
          <div><strong>Assigned Staff</strong><span>{complaint.assignedStaff || 'Not assigned'}</span></div>
          <div><strong>Location</strong><span>{complaint.location}</span></div>
          <div><strong>Submitted by</strong><span>{complaint.studentName}</span></div>
          <div><strong>Created</strong><span>{formatDate(complaint.createdAt)}</span></div>
          <div><strong>Resolved</strong><span>{formatDate(complaint.resolvedAt)}</span></div>
        </div>
        <p className="description">{complaint.description}</p>

        {complaint.images?.length > 0 && (
          <div className="gallery">
            {complaint.images.map((img) => (
              <a key={img.id} href={img.url} target="_blank" rel="noreferrer">
                <img src={img.url} alt={img.fileName} />
              </a>
            ))}
          </div>
        )}
      </div>

      <div className="grid-2">
        <div className="card">
          <h3>Status History</h3>
          {complaint.statusHistory?.length === 0 && <p className="muted">No history yet.</p>}
          <div className="timeline">
            {complaint.statusHistory.map((h) => (
              <div key={h.id} className="timeline-item">
                <span className="timeline-dot" />
                <div>
                  <strong>{h.fromStatus || 'SUBMITTED'} → {h.toStatus}</strong>
                  <small>{h.changedBy} · {formatDate(h.changedAt)}</small>
                  {h.comment && <p>{h.comment}</p>}
                </div>
              </div>
            ))}
          </div>
        </div>

        <div className="card">
          <h3>Comments ({complaint.comments?.length || 0})</h3>
          {complaint.comments?.length === 0 && <p className="muted">No comments yet.</p>}
          <div className="thread">
            {complaint.comments.map((cm) => (
              <div key={cm.id} className={`comment ${cm.resolution ? 'resolution' : ''}`}>
                <strong>{cm.authorName}</strong>
                {cm.resolution && <span className="badge status-resolved">Resolution</span>}
                <p>{cm.comment}</p>
                <small>{formatDate(cm.createdAt)}</small>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  )
}
