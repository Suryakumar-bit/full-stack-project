import { Navigate, useLocation } from 'react-router-dom'
import { useAuth } from '../context/AuthContext.jsx'

/**
 * Guards routes: requires an authenticated user and, optionally, a role.
 */
export default function ProtectedRoute({ role, children }) {
  const { user } = useAuth()
  const location = useLocation()

  if (!user) {
    return <Navigate to="/login" state={{ from: location }} replace />
  }
  if (role && user.role !== role) {
    const home = user.role === 'ADMIN' ? '/admin/dashboard'
      : user.role === 'STAFF' ? '/staff/dashboard'
      : '/student/dashboard'
    return <Navigate to={home} replace />
  }
  return children
}
