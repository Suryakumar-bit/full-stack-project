import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { apiGet, apiPostForm } from '../../api/client.js'

export default function NewComplaint() {
  const navigate = useNavigate()
  const [categories, setCategories] = useState([])
  const [form, setForm] = useState({
    title: '', description: '', location: '', priority: 'MEDIUM', categoryId: ''
  })
  const [files, setFiles] = useState([])
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  useEffect(() => {
    apiGet('/complaints/categories').then(setCategories).catch((e) => setError(e.message))
  }, [])

  function set(field) {
    return (e) => setForm({ ...form, [field]: e.target.value })
  }

  async function handleSubmit(e) {
    e.preventDefault()
    setError('')
    setLoading(true)
    try {
      const fd = new FormData()
      fd.append('complaint', new Blob([JSON.stringify(form)], { type: 'application/json' }))
      Array.from(files).forEach((f) => fd.append('files', f))
      const created = await apiPostForm('/complaints', fd)
      navigate(`/student/complaints/${created.id}`)
    } catch (err) {
      setError(err.fieldErrors ? Object.entries(err.fieldErrors).map(([, v]) => v).join(', ') : err.message)
    } finally {
      setLoading(false)
    }
  }

  return (
    <div>
      <h2 className="page-title">Raise a Complaint</h2>
      {error && <div className="alert alert-error">{error}</div>}
      <form onSubmit={handleSubmit} className="card form">
        <label>Title</label>
        <input required maxLength={200} value={form.title} onChange={set('title')} placeholder="Short summary of the issue" />

        <label>Description</label>
        <textarea required rows={5} value={form.description} onChange={set('description')} placeholder="Describe the problem in detail" />

        <label>Location</label>
        <input required maxLength={200} value={form.location} onChange={set('location')} placeholder="e.g. Lab 3, IT Block" />

        <div className="grid-2">
          <div>
            <label>Category</label>
            <select required value={form.categoryId} onChange={set('categoryId')}>
              <option value="">Select category</option>
              {categories.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
            </select>
          </div>
          <div>
            <label>Priority</label>
            <select value={form.priority} onChange={set('priority')}>
              <option value="LOW">Low</option>
              <option value="MEDIUM">Medium</option>
              <option value="HIGH">High</option>
              <option value="URGENT">Urgent</option>
            </select>
          </div>
        </div>

        <label>Attach images (JPG/PNG/WEBP, optional)</label>
        <input type="file" multiple accept="image/jpeg,image/png,image/webp"
               onChange={(e) => setFiles(e.target.files)} />

        <button className="btn btn-primary" disabled={loading}>
          {loading ? 'Submitting…' : 'Submit Complaint'}
        </button>
      </form>
    </div>
  )
}
