import { useParams } from 'react-router-dom'
import { useState } from 'react'
import useAsyncData from '../../hooks/useAsyncData.js'
import { apiGet, apiPut } from '../../api/client.js'
import ComplaintView from '../../components/ComplaintView.jsx'
import CommentForm from '../../components/CommentForm.jsx'
import Spinner from '../../components/Spinner.jsx'

const NEXT_STEP = {
  SUBMITTED: 'ASSIGNED',
  ASSIGNED: 'IN_PROGRESS',
  IN_PROGRESS: 'RESOLVED',
  RESOLVED: 'CLOSED'
}

export default function StaffComplaintDetail() {
  const { id } = useParams()
  const { data, loading, error, reload } = useAsyncData(() => apiGet(`/complaints/${id}`), [id])
  const [statusErr, setStatusErr] = useState('')
  const [comment, setComment] = useState('')
  const [saving, setSaving] = useState(false)

  async function updateStatus(toStatus) {
    setStatusErr('')
    setSaving(true)
    try {
      await apiPut(`/staff/complaints/${id}/status`, { toStatus, comment })
      setComment('')
      reload()
    } catch (err) {
      setStatusErr(err.message)
    } finally {
      setSaving(false)
    }
  }

  if (loading) return <Spinner />
  if (error) return <div className="alert alert-error">{error}</div>

  const next = NEXT_STEP[data.status]

  return (
    <div>
      <ComplaintView complaint={data} />

      {statusErr && <div className="alert alert-error">{statusErr}</div>}

      {next && next !== 'CLOSED' && (
        <div className="card action-box">
          <h3>Update Status</h3>
          {next === 'RESOLVED' && (
            <>
              <label>Resolution note (shown to the student)</label>
              <textarea rows={3} value={comment} onChange={(e) => setComment(e.target.value)} />
            </>
          )}
          <button className="btn btn-primary" disabled={saving} onClick={() => updateStatus(next)}>
            {saving ? 'Updating…' : `Mark as ${next.replace('_', ' ')}`}
          </button>
        </div>
      )}

      <CommentForm complaintId={data.id} onPosted={reload} />
    </div>
  )
}
