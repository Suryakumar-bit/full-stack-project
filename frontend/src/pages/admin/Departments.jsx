import { useState } from 'react'
import useAsyncData from '../../hooks/useAsyncData.js'
import { apiDelete, apiGet, apiPost, apiPut } from '../../api/client.js'
import Spinner from '../../components/Spinner.jsx'

const EMPTY = { name: '', description: '' }

export default function Departments() {
  const { data, loading, error, reload } = useAsyncData(() => apiGet('/admin/departments'))
  const [showModal, setShowModal] = useState(false)
  const [editId, setEditId] = useState(null)
  const [form, setForm] = useState(EMPTY)
  const [err, setErr] = useState('')

  function openCreate() {
    setEditId(null)
    setForm(EMPTY)
    setShowModal(true)
  }

  function openEdit(d) {
    setEditId(d.id)
    setForm({ name: d.name, description: d.description || '' })
    setShowModal(true)
  }

  async function submit(e) {
    e.preventDefault()
    setErr('')
    try {
      if (editId) await apiPut(`/admin/departments/${editId}`, form)
      else await apiPost('/admin/departments', form)
      setShowModal(false)
      reload()
    } catch (e2) {
      setErr(e2.message)
    }
  }

  async function remove(d) {
    if (confirm(`Delete department "${d.name}"?`)) {
      try {
        await apiDelete(`/admin/departments/${d.id}`)
        reload()
      } catch (e2) {
        setErr(e2.message)
      }
    }
  }

  if (loading) return <Spinner />
  if (error) return <div className="alert alert-error">{error}</div>

  return (
    <div>
      <div className="row-between">
        <h2 className="page-title">Departments</h2>
        <button className="btn btn-primary" onClick={openCreate}>+ Add Department</button>
      </div>

      <div className="card">
        <table className="table">
          <thead><tr><th>Name</th><th>Description</th><th>Staff</th><th>Actions</th></tr></thead>
          <tbody>
            {data.map((d) => (
              <tr key={d.id}>
                <td><strong>{d.name}</strong></td>
                <td>{d.description || '—'}</td>
                <td>{d.staffCount}</td>
                <td className="row-gap">
                  <button className="btn btn-small" onClick={() => openEdit(d)}>Edit</button>
                  <button className="btn btn-small btn-danger" onClick={() => remove(d)}>Delete</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {showModal && (
        <div className="modal-backdrop" onClick={() => setShowModal(false)}>
          <form className="modal card" onClick={(e) => e.stopPropagation()} onSubmit={submit}>
            <h3>{editId ? 'Edit Department' : 'Add Department'}</h3>
            {err && <div className="alert alert-error">{err}</div>}
            <label>Name</label>
            <input required value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} />
            <label>Description</label>
            <textarea rows={2} value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} />
            <div className="row-gap">
              <button className="btn btn-primary">{editId ? 'Save' : 'Create'}</button>
              <button type="button" className="btn" onClick={() => setShowModal(false)}>Cancel</button>
            </div>
          </form>
        </div>
      )}
    </div>
  )
}
