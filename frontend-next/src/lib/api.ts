import axios, { AxiosError, AxiosRequestConfig, InternalAxiosRequestConfig } from 'axios';

const API_URL = process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080/api';

// Create axios instance
const api = axios.create({
  baseURL: API_URL,
  withCredentials: true, // For HTTP-only cookies
  headers: {
    'Content-Type': 'application/json',
  },
});

// Request interceptor
api.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    // Get token from localStorage (access token)
    if (typeof window !== 'undefined') {
      const token = localStorage.getItem('accessToken');
      if (token && config.headers) {
        config.headers.Authorization = `Bearer ${token}`;
      }
    }
    return config;
  },
  (error: AxiosError) => {
    return Promise.reject(error);
  }
);

// Response interceptor for token refresh
api.interceptors.response.use(
  (response) => response,
  async (error: AxiosError) => {
    const originalRequest = error.config as AxiosRequestConfig & { _retry?: boolean };

    if (error.response?.status === 401 && !originalRequest._retry) {
      originalRequest._retry = true;

      try {
        // Try to refresh token
        const response = await axios.post(
          `${API_URL}/auth/refresh`,
          {},
          { withCredentials: true }
        );

        const { accessToken } = response.data.data;
        localStorage.setItem('accessToken', accessToken);

        // Retry original request
        if (originalRequest.headers) {
          originalRequest.headers.Authorization = `Bearer ${accessToken}`;
        }
        return api(originalRequest);
      } catch (refreshError) {
        // Refresh failed, redirect to login
        localStorage.removeItem('accessToken');
        if (typeof window !== 'undefined') {
          window.location.href = '/login';
        }
        return Promise.reject(refreshError);
      }
    }

    return Promise.reject(error);
  }
);

// Generic response type
export interface ApiResponse<T> {
  success: boolean;
  message?: string;
  data: T;
  errors?: Record<string, string>;
}

// Auth types
export interface LoginRequest {
  email: string;
  password: string;
  captchaToken: string;
}

export interface RegisterRequest {
  email: string;
  password: string;
  fullName: string;
  invitationToken?: string;
  collegeCode?: string;
}

export interface AuthResponse {
  accessToken: string;
  expiresIn: number;
  user: User;
}

export interface User {
  id: number;
  email: string;
  fullName: string;
  role: 'STUDENT' | 'MODERATOR' | 'ADMIN' | 'SUPERADMIN';
  collegeId: number;
  collegeName: string;
  profilePhotoUrl?: string;
  isProfileComplete: boolean;
  isEmailVerified: boolean;
}

// Auth API
export const authApi = {
  login: (data: LoginRequest) =>
    api.post<ApiResponse<AuthResponse>>('/auth/login', data),

  register: (data: RegisterRequest) =>
    api.post<ApiResponse<{ message: string }>>('/auth/register', data),

  logout: () => api.post('/auth/logout'),

  refreshToken: () => api.post<ApiResponse<AuthResponse>>('/auth/refresh'),

  getCurrentUser: () => api.get<ApiResponse<User>>('/auth/me'),

  verifyEmail: (token: string) =>
    api.post<ApiResponse<{ message: string }>>('/auth/verify-email', { token }),

  forgotPassword: (email: string) =>
    api.post<ApiResponse<{ message: string }>>('/auth/forgot-password', { email }),

  resetPassword: (token: string, password: string) =>
    api.post<ApiResponse<{ message: string }>>('/auth/reset-password', { token, password }),

  changePassword: (oldPassword: string, newPassword: string) =>
    api.post<ApiResponse<{ message: string }>>('/auth/change-password', { oldPassword, newPassword }),
};

// Student Profile types
export interface StudentProfile {
  id: number;
  rollNumber: string;
  department: string;
  course: string;
  batchYear: number;
  currentSemester: number;
  currentCgpa: number;
  activeBacklogs: number;
  totalBacklogs: number;
  tenthPercentage: number;
  twelfthPercentage: number;
  verificationStatus: 'PENDING' | 'VERIFIED' | 'REJECTED';
  placementStatus: 'NOT_PLACED' | 'PLACED' | 'NOT_ELIGIBLE';
  resumeUrl?: string;
  profilePhotoUrl?: string;
  // ... more fields
}

export interface StudentProfileRequest {
  rollNumber: string;
  department: string;
  course: string;
  batchYear: number;
  currentSemester: number;
  currentCgpa: number;
  // ... more fields
}

// Student API
export const studentApi = {
  getProfile: () =>
    api.get<ApiResponse<StudentProfile>>('/students/profile'),

  updateProfile: (data: StudentProfileRequest) =>
    api.put<ApiResponse<StudentProfile>>('/students/profile', data),

  uploadResume: (file: File) => {
    const formData = new FormData();
    formData.append('file', file);
    return api.post<ApiResponse<{ url: string }>>('/students/resume', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
  },

  uploadPhoto: (file: File) => {
    const formData = new FormData();
    formData.append('file', file);
    return api.post<ApiResponse<{ url: string }>>('/students/photo', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
  },
};

// Job types
export interface Job {
  id: number;
  companyName: string;
  companyLogo?: string;
  title: string;
  description: string;
  jobType: string;
  workMode: string;
  location: string;
  ctcMin: number;
  ctcMax: number;
  status: 'DRAFT' | 'ACTIVE' | 'CLOSED' | 'CANCELLED';
  applicationDeadline: string;
  openPositions: number;
  totalApplications: number;
  isEligible?: boolean;
  hasApplied?: boolean;
  eligibility?: {
    minCgpa: number;
    maxActiveBacklogs: number;
    allowedBranches: string[];
    allowedBatchYears: number[];
  };
}

export interface JobsResponse {
  content: Job[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

// Jobs API
export const jobsApi = {
  getActiveJobs: (page = 0, size = 20) =>
    api.get<ApiResponse<JobsResponse>>('/jobs/active', { params: { page, size } }),

  getEligibleJobs: (page = 0, size = 20) =>
    api.get<ApiResponse<JobsResponse>>('/jobs/eligible', { params: { page, size } }),

  getJob: (jobId: number) =>
    api.get<ApiResponse<Job>>(`/jobs/${jobId}`),

  checkEligibility: (jobId: number) =>
    api.get<ApiResponse<{ eligible: boolean; reasons: string[] }>>(`/jobs/${jobId}/eligibility`),

  // Admin operations
  createJob: (data: Partial<Job>) =>
    api.post<ApiResponse<Job>>('/jobs', data),

  updateJob: (jobId: number, data: Partial<Job>) =>
    api.put<ApiResponse<Job>>(`/jobs/${jobId}`, data),

  publishJob: (jobId: number) =>
    api.post<ApiResponse<Job>>(`/jobs/${jobId}/publish`),

  closeJob: (jobId: number) =>
    api.post<ApiResponse<Job>>(`/jobs/${jobId}/close`),
};

// Application types
export interface Application {
  id: number;
  jobId: number;
  companyName: string;
  jobTitle: string;
  jobType: string;
  ctcMin: number;
  ctcMax: number;
  status: string;
  currentRound: number;
  appliedAt: string;
  updatedAt: string;
}

export interface ApplicationsResponse {
  content: Application[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

// Applications API
export const applicationsApi = {
  getMyApplications: (page = 0, size = 20) =>
    api.get<ApiResponse<ApplicationsResponse>>('/applications/my-applications', { params: { page, size } }),

  applyForJob: (jobId: number) =>
    api.post<ApiResponse<Application>>(`/applications/job/${jobId}/apply`),

  withdrawApplication: (applicationId: number) =>
    api.delete<ApiResponse<void>>(`/applications/${applicationId}`),

  // Admin operations
  getJobApplications: (jobId: number, status?: string, page = 0, size = 50) =>
    api.get<ApiResponse<ApplicationsResponse>>(`/applications/job/${jobId}`, {
      params: { status, page, size },
    }),

  updateStatus: (applicationId: number, status: string, reason?: string) =>
    api.put<ApiResponse<Application>>(`/applications/${applicationId}/status`, {
      status,
      reason,
    }),

  bulkShortlist: (jobId: number, applicationIds: number[]) =>
    api.post<ApiResponse<Application[]>>(`/applications/job/${jobId}/bulk-shortlist`, applicationIds),
};

// Notifications API
export const notificationsApi = {
  getNotifications: (page = 0, size = 20) =>
    api.get<ApiResponse<{ content: Notification[]; totalElements: number }>>('/notifications', {
      params: { page, size },
    }),

  getUnreadCount: () =>
    api.get<ApiResponse<{ count: number }>>('/notifications/unread-count'),

  markAsRead: (notificationId: number) =>
    api.put<ApiResponse<void>>(`/notifications/${notificationId}/read`),

  markAllAsRead: () => api.put<ApiResponse<void>>('/notifications/mark-all-read'),
};

// Admin API
export const adminApi = {
  getAnalytics: (batchYear?: number) =>
    api.get<ApiResponse<PlacementAnalytics>>('/admin/analytics', {
      params: batchYear ? { batchYear } : {},
    }),

  getCollege: (collegeId: number) =>
    api.get<ApiResponse<College>>(`/admin/colleges/${collegeId}`),

  updateCollege: (collegeId: number, data: Partial<College>) =>
    api.put<ApiResponse<College>>(`/admin/colleges/${collegeId}`, data),

  bulkInvite: (data: BulkInviteRequest) =>
    api.post<ApiResponse<BulkOperationResult>>('/admin/bulk/invite', data),

  bulkVerify: (studentIds: number[], status: string, reason?: string) =>
    api.post<ApiResponse<BulkOperationResult>>('/admin/bulk/verify', {
      studentIds,
      status,
      reason,
    }),
};

// Additional types
export interface Notification {
  id: number;
  type: string;
  title: string;
  message: string;
  link?: string;
  isRead: boolean;
  createdAt: string;
}

export interface PlacementAnalytics {
  overview: {
    totalStudents: number;
    placedStudents: number;
    placementPercentage: number;
    averageCtc: number;
    highestCtc: number;
    activeJobs: number;
  };
  departmentStats: Array<{
    department: string;
    totalStudents: number;
    placedStudents: number;
    placementPercentage: number;
    averageCtc: number;
  }>;
  topCompanies: Array<{
    companyName: string;
    totalOffers: number;
    minCtc: number;
    maxCtc: number;
  }>;
}

export interface College {
  id: number;
  name: string;
  code: string;
  departments: string[];
  courses: string[];
  batchYears: number[];
}

export interface BulkInviteRequest {
  invitees: Array<{
    email: string;
    name?: string;
    rollNumber?: string;
    department?: string;
  }>;
  role: 'STUDENT' | 'MODERATOR';
  batchYear?: number;
  customMessage?: string;
}

export interface BulkOperationResult {
  successful: string[];
  failed: Record<string, string>;
  successCount: number;
  failedCount: number;
}

export default api;
