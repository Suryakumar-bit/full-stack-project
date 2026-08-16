import { useParams } from 'react-router-dom'
import { useEffect, useState } from 'react'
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

export default function AdminComplaintDetail() {
  const { id } = useParams()
  const { data, loading, error, reload } = useAsyncData(() => apiGet(`/complaints/${id}`), [id])

  const [staffList, setStaffList] = useState([])
  const [assignStaffId, setAssignStaffId] = useState('')
  const [assignMsg, setAssignMsg] = useState('')
  const [statusErr, setStatusErr] = useState('')
  const [comment, setComment] = useState('')
  const [saving, setSaving] = useState(false)

  useEffect(() => {
    apiGet('/admin/staff').then((list) => {
      setStaffList(list)
      setAssignStaffId(data?.assignedStaff ? list.find((s) => s.name === data.assignedStaff)?.id ?? '' : '')
    }).catch(() => {})
  }, [data?.assignedStaff])

  async function assign() {
    setAssignMsg('')
    try {
      await apiPut(`/admin/complaints/${id}/assign`, { staffId: assignStaffId || null, departmentId: null })
      setAssignMsg('Assigned successfully')
      reload()
    } catch (err) {
      setAssignMsg(err.message)
    }
  }

  async function updateStatus(toStatus) {
    setStatusErr('')
    setSaving(true)
    try {
      await apiPut(`/admin/complaints/${id}/status`, { toStatus, comment })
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
      {assignMsg && <div className="alert alert-info">{assignMsg}</div>}

      <div className="grid-2">
        <div className="card action-box">
          <h3>Assign</h3>
          <label>Staff member</label>
          <select value={assignStaffId} onChange={(e) => setAssignStaffId(e.target.value)}>
            <option value="">— Not assigned —</option>
            {staffList.map((s) => <option key={s.id} value={s.id}>{s.name} ({s.departmentName})</option>)}
          </select>
          <button className="btn btn-primary" onClick={assign}>Assign Staff</button>
        </div>

        {next && (
          <div className="card action-box">
            <h3>Update Status</h3>
            {next === 'RESOLVED' && (
              <>
                <label>Resolution note</label>
                <textarea rows={3} value={comment} onChange={(e) => setComment(e.target.value)} />
              </>
            )}
            <button className="btn btn-primary" disabled={saving} onClick={() => updateStatus(next)}>
              {saving ? 'Updating…' : `Mark as ${next.replace('_', ' ')}`}
            </button>
          </div>
        )}
      </div>

      <CommentForm complaintId={data.id} onPosted={reload} />
    </div>
  )
}
