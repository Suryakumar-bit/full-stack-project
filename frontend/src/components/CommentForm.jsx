import { useState } from 'react'
import { apiPost } from '../api/client.js'

export default function CommentForm({ complaintId, onPosted }) {
  const [text, setText] = useState('')
  const [error, setError] = useState('')
  const [sending, setSending] = useState(false)

  async function handleSubmit(e) {
    e.preventDefault()
    if (!text.trim()) return
    setSending(true)
    setError('')
    try {
      await apiPost(`/complaints/${complaintId}/comments`, { comment: text })
      setText('')
      onPosted()
    } catch (err) {
      setError(err.message)
    } finally {
      setSending(false)
    }
  }

  return (
    <form onSubmit={handleSubmit} className="card comment-form">
      <textarea rows={2} placeholder="Write a comment…" value={text}
                onChange={(e) => setText(e.target.value)} />
      {error && <div className="alert alert-error">{error}</div>}
      <button className="btn btn-primary" disabled={sending || !text.trim()}>
        {sending ? 'Posting…' : 'Post Comment'}
      </button>
    </form>
  )
}
