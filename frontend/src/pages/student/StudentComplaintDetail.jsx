import { useParams } from 'react-router-dom'
import useAsyncData from '../../hooks/useAsyncData.js'
import { apiGet, apiPost } from '../../api/client.js'
import ComplaintView from '../../components/ComplaintView.jsx'
import CommentForm from '../../components/CommentForm.jsx'
import Spinner from '../../components/Spinner.jsx'
import { useState } from 'react'

export default function StudentComplaintDetail() {
  const { id } = useParams()
  const { data, loading, error, reload } = useAsyncData(() => apiGet(`/complaints/${id}`), [id])
  const [rating, setRating] = useState(5)
  const [fbComment, setFbComment] = useState('')
  const [fbMsg, setFbMsg] = useState('')
  const [fbErr, setFbErr] = useState('')

  if (loading) return <Spinner />
  if (error) return <div className="alert alert-error">{error}</div>

  const canFeedback = data.status === 'RESOLVED' && !data.feedback

  async function submitFeedback(e) {
    e.preventDefault()
    setFbErr('')
    try {
      await apiPost(`/complaints/${data.id}/feedback`, { rating, comment: fbComment })
      setFbMsg('Thank you for your feedback!')
      reload()
    } catch (err) {
      setFbErr(err.message)
    }
  }

  return (
    <div>
      <ComplaintView complaint={data} />
      <CommentForm complaintId={data.id} onPosted={reload} />

      {canFeedback && (
        <form onSubmit={submitFeedback} className="card">
          <h3>Rate this service</h3>
          {fbErr && <div className="alert alert-error">{fbErr}</div>}
          {fbMsg && <div className="alert alert-success">{fbMsg}</div>}
          <label>Rating</label>
          <div className="stars">
            {[1, 2, 3, 4, 5].map((r) => (
              <button type="button" key={r} className={'star' + (r <= rating ? ' on' : '')}
                      onClick={() => setRating(r)}>★</button>
            ))}
          </div>
          <label>Comment (optional)</label>
          <textarea rows={2} value={fbComment} onChange={(e) => setFbComment(e.target.value)} />
          <button className="btn btn-primary">Submit Feedback</button>
        </form>
      )}
      {data.feedback && (
        <div className="card">
          <h3>Your feedback</h3>
          <div className="stars static">{'★'.repeat(data.feedback.rating)}<span>{'☆'.repeat(5 - data.feedback.rating)}</span></div>
          {data.feedback.comment && <p>{data.feedback.comment}</p>}
        </div>
      )}
    </div>
  )
}
