import React, { createContext, useContext, useState, useEffect } from 'react';
import { authAPI } from '../services/api';

const AuthContext = createContext(null);

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(null);
  const [token, setToken] = useState(null);
  const [loading, setLoading] = useState(true);

  // Validate token by calling the /me endpoint
  const validateToken = async (storedToken) => {
    try {
      // Make API call to validate token
      const response = await authAPI.getCurrentUser();
      const userData = response.data.data || response.data;

      if (userData && userData.id) {
        // Token is valid, update user state with fresh data from server
        const normalizedUser = {
          id: userData.id,
          email: userData.email,
          fullName: userData.fullName,
          role: (userData.role || '').toLowerCase(),
          collegeId: userData.collegeId,
          assignedDepartment: userData.assignedDepartment,
          isActive: userData.isActive,
        };
        setUser(normalizedUser);
        setToken(storedToken);
        localStorage.setItem('user', JSON.stringify(normalizedUser));
        return true;
      }
      return false;
    } catch (error) {
      console.warn('Token validation failed:', error.message);
      return false;
    }
  };

  // Clear all auth data
  const clearAuthData = () => {
    setUser(null);
    setToken(null);
    localStorage.removeItem('token');
    localStorage.removeItem('refreshToken');
    localStorage.removeItem('user');
  };

  useEffect(() => {
    const initializeAuth = async () => {
      const storedToken = localStorage.getItem('token');
      const storedUser = localStorage.getItem('user');

      if (storedToken && storedUser) {
        // Validate the stored token with the backend
        const isValid = await validateToken(storedToken);

        if (!isValid) {
          // Token is invalid or expired, clear the session
          console.log('Stored token is invalid, clearing session...');
          clearAuthData();
        }
      }
      setLoading(false);
    };

    initializeAuth();
  }, []);

  const login = (userData, authToken, refreshToken = null) => {
    setUser(userData);
    setToken(authToken);
    localStorage.setItem('token', authToken);
    if (refreshToken) {
      localStorage.setItem('refreshToken', refreshToken);
    }
    localStorage.setItem('user', JSON.stringify(userData));
  };

  const logout = () => {
    clearAuthData();
  };

  const updateUser = (userData) => {
    setUser(userData);
    localStorage.setItem('user', JSON.stringify(userData));
  };

  // Normalize role by removing underscores (super_admin -> superadmin)
  const normalizedRole = (user?.role || '').toLowerCase().replace(/_/g, '');

  const value = {
    user,
    token,
    loading,
    login,
    logout,
    updateUser,
    isAuthenticated: !!token,
    isAdmin: normalizedRole === 'admin' || normalizedRole === 'superadmin',
    isSuperAdmin: normalizedRole === 'superadmin',
    isModerator: normalizedRole === 'moderator',
    isStudent: normalizedRole === 'student',
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
};

export const useAuth = () => {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
};

