import { Navigate } from 'react-router-dom'
import { getRole, isAuthenticated } from '../services/auth'
import { homePathForRole } from '../services/navigation'

export default function ProtectedRoute({ children, roles }) {
  if (!isAuthenticated()) {
    return <Navigate to="/login" replace />
  }

  if (roles?.length) {
    const role = getRole()
    if (!roles.includes(role)) {
      return <Navigate to={homePathForRole(role)} replace />
    }
  }

  return children
}
