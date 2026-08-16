import { NavLink, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext.jsx'
import NotificationBell from './NotificationBell.jsx'

const NAV = {
  STUDENT: [
    { to: '/student/dashboard', label: 'Dashboard', icon: '📊' },
    { to: '/student/complaints', label: 'My Complaints', icon: '📋' },
    { to: '/student/complaints/new', label: 'New Complaint', icon: '➕' },
    { to: '/student/profile', label: 'Profile', icon: '👤' }
  ],
  STAFF: [
    { to: '/staff/dashboard', label: 'Dashboard', icon: '📊' },
    { to: '/staff/complaints', label: 'Complaints', icon: '📋' },
    { to: '/staff/profile', label: 'Profile', icon: '👤' }
  ],
  ADMIN: [
    { to: '/admin/dashboard', label: 'Dashboard', icon: '📊' },
    { to: '/admin/complaints', label: 'Complaints', icon: '📋' },
    { to: '/admin/students', label: 'Students', icon: '🎓' },
    { to: '/admin/staff', label: 'Staff', icon: '🧑‍🔧' },
    { to: '/admin/departments', label: 'Departments', icon: '🏢' },
    { to: '/admin/categories', label: 'Categories', icon: '🏷️' },
    { to: '/admin/analytics', label: 'Analytics', icon: '📈' }
  ]
}

export default function Layout({ children }) {
  const { user, logout } = useAuth()
  const navigate = useNavigate()
  const items = NAV[user?.role] || []

  function handleLogout() {
    logout()
    navigate('/login')
  }

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="brand">
          <span className="brand-icon">🏫</span>
          <div>
            <strong>Smart Campus</strong>
            <small>Complaint Management</small>
          </div>
        </div>
        <nav className="nav">
          {items.map((item) => (
            <NavLink key={item.to} to={item.to}
                     className={({ isActive }) => 'nav-link' + (isActive ? ' active' : '')}>
              <span>{item.icon}</span> {item.label}
            </NavLink>
          ))}
        </nav>
        <div className="sidebar-foot">
          <button className="btn btn-ghost" onClick={handleLogout}>🚪 Logout</button>
        </div>
      </aside>

      <div className="main-col">
        <header className="topbar">
          <h1 className="topbar-title">
            {user?.role === 'ADMIN' ? 'Admin Panel' : user?.role === 'STAFF' ? 'Staff Portal' : 'Student Portal'}
          </h1>
          <div className="topbar-right">
            <NotificationBell />
            <div className="avatar-chip">
              <span className="avatar">{user?.name?.[0]?.toUpperCase()}</span>
              <div>
                <strong>{user?.name}</strong>
                <small>{user?.role}</small>
              </div>
            </div>
          </div>
        </header>
        <main className="content">{children}</main>
      </div>
    </div>
  )
}
