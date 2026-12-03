import { Navigate, Outlet, useLocation } from "react-router-dom"
import { useAuth } from "../../hooks/auth/useAuth.ts"
import { PacmanSpinner } from "../common/loaders/spinners/PacmanSpinner.tsx"

const ProtectedRoute = () => {
  const { isAuthenticated, isLoading } = useAuth()
  const location = useLocation()

  if (isLoading) {
    return <PacmanSpinner />
  }

  if (!isAuthenticated) {
    return <Navigate to="/login" state={{ from: location }} replace />
  }

  return <Outlet />
}

export default ProtectedRoute
