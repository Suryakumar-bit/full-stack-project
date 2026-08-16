import { useEffect, useRef, useState } from 'react'
import { useAuth } from '../context/AuthContext.jsx'
import { apiGet, apiPut } from '../api/client.js'

/**
 * Notification bell in the top bar. Endpoint depends on the user's role.
 */
export default function NotificationBell() {
  const { user } = useAuth()
  const [open, setOpen] = useState(false)
  const [notifications, setNotifications] = useState([])
  const [unread, setUnread] = useState(0)
  const ref = useRef(null)

  const base = user?.role === 'ADMIN' ? '/admin' : user?.role === 'STAFF' ? '/staff' : '/student'

  async function load() {
    const [list, count] = await Promise.all([
      apiGet(`${base}/notifications`),
      apiGet(`${base}/notifications/unread-count`)
    ])
    setNotifications(list)
    setUnread(count)
  }

  useEffect(() => {
    load()
    const id = setInterval(load, 30000)
    return () => clearInterval(id)
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [base])

  useEffect(() => {
    function onClick(e) {
      if (ref.current && !ref.current.contains(e.target)) setOpen(false)
    }
    document.addEventListener('mousedown', onClick)
    return () => document.removeEventListener('mousedown', onClick)
  }, [])

  async function markRead(id) {
    await apiPut(`${base}/notifications/${id}/read`)
    load()
  }

  async function markAllRead() {
    await apiPut(`${base}/notifications/read-all`)
    load()
  }

  return (
    <div className="bell" ref={ref}>
      <button className="bell-btn" onClick={() => setOpen(!open)}>
        🔔
        {unread > 0 && <span className="bell-dot">{unread}</span>}
      </button>
      {open && (
        <div className="bell-panel">
          <div className="bell-head">
            <strong>Notifications</strong>
            <button className="link" onClick={markAllRead}>Mark all read</button>
          </div>
          <div className="bell-list">
            {notifications.length === 0 && <p className="muted">No notifications</p>}
            {notifications.map((n) => (
              <div key={n.id} className={`bell-item ${n.read ? '' : 'unread'}`}
                   onClick={() => markRead(n.id)}>
                <strong>{n.title}</strong>
                <span>{n.message}</span>
              </div>
            ))}
          </div>
        </div>
      )}
    </div>
  )
}
