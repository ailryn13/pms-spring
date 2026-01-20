import axios from 'axios';

const API_BASE_URL = 'http://localhost:8081/api';

// Create axios instance
const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
  withCredentials: true, // Enable sending cookies with requests
});

// Add request interceptor to include token
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// Track if we're currently refreshing token to avoid multiple refresh attempts
let isRefreshing = false;
let failedQueue = [];

const processQueue = (error, token = null) => {
  failedQueue.forEach(prom => {
    if (error) {
      prom.reject(error);
    } else {
      prom.resolve(token);
    }
  });
  failedQueue = [];
};

// Add response interceptor for error handling
api.interceptors.response.use(
  (response) => response,
  async (error) => {
    const originalRequest = error.config;

    // Handle network errors or no response
    if (!error.response) {
      console.error('Network error or no response:', error);
      error.message = 'Network error. Please check your connection.';
      return Promise.reject(error);
    }

    // Handle authentication errors
    const isLoginEndpoint = error.config?.url?.includes('/auth/login') ||
      error.config?.url?.includes('/auth/register') ||
      error.config?.url?.includes('/auth/refresh');

    if (error.response?.status === 401 && !isLoginEndpoint && !originalRequest._retry) {
      if (isRefreshing) {
        // If already refreshing, queue this request
        return new Promise((resolve, reject) => {
          failedQueue.push({ resolve, reject });
        }).then(token => {
          originalRequest.headers.Authorization = `Bearer ${token}`;
          return api(originalRequest);
        }).catch(err => {
          return Promise.reject(err);
        });
      }

      originalRequest._retry = true;
      isRefreshing = true;

      try {
        // Attempt to refresh token
        const refreshToken = localStorage.getItem('refreshToken');
        if (!refreshToken) {
          throw new Error('No refresh token available');
        }

        // Backend expects refreshToken as query param
        const response = await axios.post(`${API_BASE_URL}/auth/refresh?refreshToken=${refreshToken}`, {}, {
          // withCredentials: true // Not strictly needed if not using cookies, but harmless
        });

        // Handle flat response structure or nested data
        const resData = response.data.data || response.data;
        const newToken = resData.accessToken || resData.token;
        const newRefreshToken = resData.refreshToken;

        if (!newToken) {
          throw new Error('Invalid refresh response');
        }

        localStorage.setItem('token', newToken);
        if (newRefreshToken) {
          localStorage.setItem('refreshToken', newRefreshToken);
        }

        // Update authorization header
        api.defaults.headers.common['Authorization'] = `Bearer ${newToken}`;
        originalRequest.headers.Authorization = `Bearer ${newToken}`;

        processQueue(null, newToken);
        isRefreshing = false;

        return api(originalRequest);
      } catch (refreshError) {
        processQueue(refreshError, null);
        isRefreshing = false;

        // Clear auth data and redirect to login
        console.warn('Token refresh failed - redirecting to login', refreshError);
        localStorage.removeItem('token');
        localStorage.removeItem('refreshToken');
        localStorage.removeItem('user');

        const authError = new Error('Session expired. Please login again.');
        authError.isAuthError = true;

        setTimeout(() => {
          window.location.href = '/';
        }, 100);

        return Promise.reject(authError);
      }
    }

    // Handle JSON parse errors in response
    if (error.message && error.message.includes('JSON')) {
      console.error('JSON parse error:', error);
      error.message = 'Server returned invalid response. Please try again.';
    }

    return Promise.reject(error);
  }
);

// College API
export const collegeAPI = {
  getAll: () => api.get('/v1/super-admin/colleges'),
  getById: (id) => api.get(`/v1/super-admin/colleges/${id}`),
  create: (data) => api.post('/v1/super-admin/colleges', data),
  delete: (id) => api.delete(`/v1/super-admin/colleges/${id}`),
};

// Auth API
export const authAPI = {
  register: (data) => api.post('/auth/register', data),
  registerInvited: (data) => api.post('/auth/register-invited', data),
  login: (data) => api.post('/auth/login', data),
  logout: () => api.post('/auth/logout'),
  getCurrentUser: () => api.get('/auth/me'),
  // Real captcha endpoint
  getCaptcha: () => api.get('/auth/captcha'),
  validateCaptcha: (captchaId, captchaInput) => api.post('/auth/captcha/validate', null, { params: { captchaId, captchaInput } }),
  refreshToken: () => api.post('/auth/refresh'),
  forgotPassword: (data) => api.post('/auth/forgot-password', data),
  resetPassword: (data) => api.post('/auth/reset-password', data),
  changePassword: (data) => api.put('/auth/change-password', data),
};

// Invitation API
export const invitationAPI = {
  create: (data) => api.post('/v1/invitations', data),
  createBulk: (data) => api.post('/v1/invitations/bulk', data),
  getAll: (status = null) => api.get('/v1/invitations', { params: { status } }),
  verify: (token) => api.get(`/v1/invitations/verify/${token}`),
  resend: (id) => api.post(`/v1/invitations/${id}/resend`),
  cancel: (id) => api.delete(`/v1/invitations/${id}`),
};

// Public API
export const publicAPI = {
  getColleges: () => api.get('/v1/public/colleges'),
};

// Job API
export const jobAPI = {
  getAll: (status = null, params = {}) => api.get('/jobs', { params: { status, ...params } }),
  getById: (id) => api.get(`/jobs/${id}`),
  create: (data) => api.post('/jobs', data),
  update: (id, data) => api.put(`/jobs/${id}`, data),
  changeStatus: (id, status) => api.put(`/jobs/${id}/status`, { status }),
  delete: (id) => api.delete(`/jobs/${id}`),
};

// User API
export const userAPI = {
  getAll: (role = null) => api.get('/users', { params: { role } }),
  getById: (id) => api.get(`/users/${id}`),
  create: (data) => api.post('/users', data),
  update: (id, data) => api.put(`/users/${id}`, data),
  approve: (id, isApproved) => api.put(`/users/${id}/approve`, null, { params: { isApproved } }),
  updateStatus: (id, isActive) => api.put(`/users/${id}/status`, { status: isActive ? 'active' : 'inactive' }),
  delete: (id) => api.delete(`/users/${id}`),
};

// Application API
export const applicationAPI = {
  create: (data) => api.post('/applications', data),
  // Get student's own applications
  getAll: (jobId = null) => api.get('/student/applications', { params: { jobId } }),
  // Get applications for admin/moderator
  getByJob: (jobId) => api.get(`/jobs/${jobId}/applications`),
  getById: (id) => api.get(`/applications/${id}`),
  updateStatus: (id, status) => api.put(`/applications/${id}/status`, null, { params: { status } }),
};

// Eligibility API
export const eligibilityAPI = {
  checkEligibility: (studentId, jobId) => api.get(`/v1/eligibility/check/${studentId}/job/${jobId}`),
  getEligibleStudents: (jobId) => api.get(`/v1/eligibility/job/${jobId}/eligible-students`),
  getIneligibleStudents: (jobId) => api.get(`/v1/eligibility/job/${jobId}/ineligible-students`),
};

// Student Preferences API
export const preferencesAPI = {
  getFilters: () => {
    const saved = localStorage.getItem('studentFilters');
    return Promise.resolve({ data: saved ? JSON.parse(saved) : {} });
  },
  saveFilters: (data) => {
    localStorage.setItem('studentFilters', JSON.stringify(data));
    return Promise.resolve({ data });
  },
  getNotificationSettings: () => {
    const saved = localStorage.getItem('notificationSettings');
    return Promise.resolve({ data: saved ? JSON.parse(saved) : { email: true, push: false } });
  },
  updateNotificationSettings: (data) => {
    localStorage.setItem('notificationSettings', JSON.stringify(data));
    return Promise.resolve({ data });
  },
};

// Notifications API (mock for now)
export const notificationAPI = {
  getAll: (params = {}) => {
    const notifications = JSON.parse(localStorage.getItem('notifications') || '[]');
    return Promise.resolve({ data: notifications });
  },
  markAsRead: (id) => {
    const notifications = JSON.parse(localStorage.getItem('notifications') || '[]');
    const updated = notifications.map(n => n.id === id ? { ...n, read: true } : n);
    localStorage.setItem('notifications', JSON.stringify(updated));
    return Promise.resolve({ data: { success: true } });
  },
  markAllAsRead: () => {
    const notifications = JSON.parse(localStorage.getItem('notifications') || '[]');
    const updated = notifications.map(n => ({ ...n, read: true }));
    localStorage.setItem('notifications', JSON.stringify(updated));
    return Promise.resolve({ data: { success: true } });
  },
  delete: (id) => {
    const notifications = JSON.parse(localStorage.getItem('notifications') || '[]');
    const updated = notifications.filter(n => n.id !== id);
    localStorage.setItem('notifications', JSON.stringify(updated));
    return Promise.resolve({ data: { success: true } });
  },
};

// Upload API
export const uploadAPI = {
  uploadResume: (formData) => api.post('/upload/resume', formData, {
    headers: {
      'Content-Type': 'multipart/form-data',
    },
  }),
  uploadPhoto: (formData) => api.post('/upload/photo', formData, {
    headers: {
      'Content-Type': 'multipart/form-data',
    },
  }),
  uploadDocument: (formData) => api.post('/upload/document', formData, {
    headers: {
      'Content-Type': 'multipart/form-data',
    },
  }),
  getUserFiles: () => api.get('/upload/files'),
  deleteResume: () => api.delete('/upload/resume'),
};

// Eligibility Management API (Admin/Moderator)
export const eligibilityManagementAPI = {
  getStudentEligibilityStatus: (studentId) => api.get(`/eligibility/student/${studentId}/status`),
  verifyPersonalInfo: (studentId, verified = true, notes = '') =>
    api.post(`/eligibility/student/${studentId}/verify/personal`, { verified, notes }),
  verifyAcademicInfo: (studentId, verified = true, notes = '') =>
    api.post(`/eligibility/student/${studentId}/verify/academic`, { verified, notes }),
};

// Student API
export const studentAPI = {
  getProfile: () => api.get('/student/profile'),
  updateProfile: (data) => api.put('/student/profile', data),
  uploadPhoto: (formData) => api.post('/student/photo', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  }),
  uploadResume: (formData) => api.post('/student/resume', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  }),
  getDashboard: () => api.get('/student/dashboard'),
  // PATCH: Added to prevent crash - backend endpoints missing
  getEligibleJobs: async () => {
    try {
      // Fallback to getting all open jobs
      const response = await api.get('/jobs');
      const jobs = response.data.data.content || [];
      return {
        data: {
          eligibleJobs: jobs,
          nonEligibleJobs: []
        }
      };
    } catch (error) {
      console.error('Error fetching jobs fallback:', error);
      return { data: { eligibleJobs: [], nonEligibleJobs: [] } };
    }
  },
  getOffers: () => Promise.resolve({
    data: {
      success: true,
      offers: [],
      placed: false
    }
  }),
};

// Admin API
export const adminAPI = {
  // Dashboard
  getDashboard: () => api.get('/admin/dashboard'),

  // Moderators
  getModerators: () => api.get('/admin/moderators'),
  createModerator: (data) => api.post('/admin/moderators', data),
  updateModerator: (id, data) => api.put(`/admin/moderators/${id}`, data),
  toggleModeratorStatus: (id) => api.patch(`/admin/moderators/${id}/status`),

  // Job Notifications
  notifyStudentsForJob: (jobId) => api.post(`/admin/jobs/${jobId}/notify`),

  // Job Management
  createJob: (data) => api.post('/admin/jobs', data),
  updateJob: (id, data) => api.put(`/admin/jobs/${id}`, data),
  toggleJobStatus: (id) => api.patch(`/admin/jobs/${id}/status`),
};

// Moderator API
export const moderatorAPI = {
  getJobs: () => api.get('/moderator/jobs'),
  getJobStudents: (jobId) => api.get(`/moderator/jobs/${jobId}/students`),

  // Student management
  getStudents: (includeDeleted = false) => api.get('/moderator/students', { params: { includeDeleted } }),
  blockStudent: (studentId, reason) => api.put(`/moderator/students/${studentId}/block`, { reason }),
  unblockStudent: (studentId) => api.put(`/moderator/students/${studentId}/unblock`),
  deleteStudent: (studentId, reason) => api.delete(`/moderator/students/${studentId}`, { data: { reason } }),
};

// Verification API - Maps to ModeratorController
export const verificationAPI = {
  getQueue: () => api.get('/moderator/pending-verifications'),
  getDetails: (studentId) => api.get(`/moderator/students/${studentId}`),
  approve: (studentId, notes = '') => api.post(`/moderator/verify/${studentId}`, { approved: true, notes }),
  reject: (studentId, reason) => api.post(`/moderator/verify/${studentId}`, { approved: false, notes: reason }),
};

// Statistics API
export const statisticsAPI = {
  getPlacementStatistics: (params) => api.get('/v1/statistics/placement', { params }),
  getDashboardStats: () => api.get('/v1/statistics/dashboard'),
};

export default api;
