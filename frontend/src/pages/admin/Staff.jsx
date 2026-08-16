import { useEffect, useState } from 'react'
import useAsyncData from '../../hooks/useAsyncData.js'
import { apiDelete, apiGet, apiPost, apiPut } from '../../api/client.js'
import Spinner from '../../components/Spinner.jsx'

const EMPTY = { name: '', email: '', phone: '', password: '', departmentId: '', designation: '' }

export default function StaffManage() {
  const { data, loading, error, reload } = useAsyncData(() => apiGet('/admin/staff'))
  const [departments, setDepartments] = useState([])
  const [showModal, setShowModal] = useState(false)
  const [form, setForm] = useState(EMPTY)
  const [editId, setEditId] = useState(null)
  const [msg, setMsg] = useState('')
  const [err, setErr] = useState('')

  useEffect(() => {
    apiGet('/admin/departments').then(setDepartments).catch(() => {})
  }, [])

  function openCreate() {
    setEditId(null)
    setForm(EMPTY)
    setShowModal(true)
  }

  function openEdit(s) {
    setEditId(s.id)
    setForm({ name: s.name, email: s.email, phone: s.phone, password: '', departmentId: s.departmentId, designation: s.designation })
    setShowModal(true)
  }

  async function submit(e) {
    e.preventDefault()
    setErr('')
    setMsg('')
    try {
      if (editId) {
        await apiPut(`/admin/staff/${editId}`, {
          name: form.name, phone: form.phone, departmentId: form.departmentId, designation: form.designation
        })
      } else {
        await apiPost('/admin/staff', form)
      }
      setShowModal(false)
      reload()
    } catch (e2) {
      setErr(e2.message)
    }
  }

  async function toggle(s) {
    await apiPut(`/admin/staff/${s.id}/toggle-active`)
    reload()
  }

  async function remove(s) {
    if (confirm(`Delete ${s.name}?`)) {
      await apiDelete(`/admin/staff/${s.id}`)
      reload()
    }
  }

  if (loading) return <Spinner />
  if (error) return <div className="alert alert-error">{error}</div>

  return (
    <div>
      <div className="row-between">
        <h2 className="page-title">Staff Management</h2>
        <button className="btn btn-primary" onClick={openCreate}>+ Add Staff</button>
      </div>

      <div className="card">
        <table className="table">
          <thead>
            <tr><th>Name</th><th>Email</th><th>Designation</th><th>Department</th><th>Status</th><th>Actions</th></tr>
          </thead>
          <tbody>
            {data.map((s) => (
              <tr key={s.id}>
                <td>{s.name}</td>
                <td>{s.email}</td>
                <td>{s.designation || '—'}</td>
                <td>{s.departmentName || '—'}</td>
                <td>
                  <span className={`badge ${s.active ? 'status-resolved' : 'status-closed'}`}>
                    {s.active ? 'Active' : 'Deactivated'}
                  </span>
                </td>
                <td className="row-gap">
                  <button className="btn btn-small" onClick={() => openEdit(s)}>Edit</button>
                  <button className="btn btn-small" onClick={() => toggle(s)}>
                    {s.active ? 'Deactivate' : 'Activate'}
                  </button>
                  <button className="btn btn-small btn-danger" onClick={() => remove(s)}>Delete</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {showModal && (
        <div className="modal-backdrop" onClick={() => setShowModal(false)}>
          <form className="modal card" onClick={(e) => e.stopPropagation()} onSubmit={submit}>
            <h3>{editId ? 'Edit Staff' : 'Add Staff'}</h3>
            {msg && <div className="alert alert-success">{msg}</div>}
            {err && <div className="alert alert-error">{err}</div>}
            <label>Name</label>
            <input required value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} />
            <label>Email</label>
            <input type="email" required disabled={!!editId} value={form.email}
                   onChange={(e) => setForm({ ...form, email: e.target.value })} />
            {!editId && (
              <>
                <label>Password</label>
                <input type="password" required minLength={6} value={form.password}
                       onChange={(e) => setForm({ ...form, password: e.target.value })} />
              </>
            )}
            <label>Phone</label>
            <input value={form.phone} onChange={(e) => setForm({ ...form, phone: e.target.value })} />
            <label>Designation</label>
            <input value={form.designation} onChange={(e) => setForm({ ...form, designation: e.target.value })} />
            <label>Department</label>
            <select required value={form.departmentId} onChange={(e) => setForm({ ...form, departmentId: e.target.value })}>
              <option value="">Select department</option>
              {departments.map((d) => <option key={d.id} value={d.id}>{d.name}</option>)}
            </select>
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
