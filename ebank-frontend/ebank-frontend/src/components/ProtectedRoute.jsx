import React from 'react'
import { Navigate } from 'react-router-dom'
import { useAuth } from '../state/auth.jsx'

export default function ProtectedRoute({ children, allowRoles }) {
  const { isAuthenticated, role } = useAuth()
  if (!isAuthenticated) return <Navigate to="/login" replace />
  if (allowRoles && !allowRoles.includes(role)) return <Navigate to="/unauthorized" replace />
  return children
}
