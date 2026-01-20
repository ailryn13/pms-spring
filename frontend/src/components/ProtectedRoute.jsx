import React from 'react';
import { Navigate } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';

export default function ProtectedRoute({ children, allowedRoles = [] }) {
  const { isAuthenticated, user, loading } = useAuth();

  if (loading) {
    return (
      <div className="min-h-screen flex items-center justify-center">
        <div className="text-center">
          <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-indigo-600 mx-auto"></div>
          <p className="mt-4 text-gray-600">Loading...</p>
        </div>
      </div>
    );
  }

  if (!isAuthenticated) {
    return <Navigate to="/" replace />;
  }

  // Normalize role by removing underscores and converting to lowercase
  // super_admin should have all admin privileges
  const normalizeRole = (r) => (r || '').toLowerCase().replace(/_/g, '');
  const userRole = normalizeRole(user?.role);

  // Check if user role is allowed (or if superadmin accessing admin routes)
  const isAllowed = allowedRoles.length === 0 ||
    allowedRoles.some(role => normalizeRole(role) === userRole) ||
    (userRole === 'superadmin' && allowedRoles.some(role => normalizeRole(role) === 'admin'));

  if (!isAllowed) {
    return <Navigate to="/dashboard" replace />;
  }

  return children;
}
