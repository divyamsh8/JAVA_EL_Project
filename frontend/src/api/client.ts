import axios from 'axios';
import {
  ApiResponse,
  LoginResponse,
  UserSummary,
  StudentProfile,
  AttendanceData,
  CieMarksData,
  ResultsData,
  TimetableData,
  AnnouncementItem,
  FeeData,
  NoticeItem,
  TermItem,
  TermLinkItem,
  AdminStatsData,
  SiblingSummary,
  CalendarEventItem,
  LeaveRequestItem,
  FeedbackItem,
  MentorAppointmentItem,
  PaymentItem,
  NotificationItem,
  TenantConfig,
} from '../types';

const api = axios.create({
  baseURL: '/api/v1',
  headers: {
    'Content-Type': 'application/json',
  },
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  const tenant = localStorage.getItem('portal_tenant') || 'die';
  config.headers['X-Tenant'] = tenant;
  return config;
});

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401 && !window.location.pathname.includes('/login')) {
      // Don't auto-redirect if already on login page
    }
    return Promise.reject(error);
  }
);

export const authApi = {
  login: async (data: {
    username: string;
    day?: string;
    month?: string;
    year?: string;
    password?: string;
    termCode?: string;
  }): Promise<LoginResponse> => {
    const res = await api.post<LoginResponse>('/auth/login', data);
    return res.data;
  },

  getCurrentUser: async (): Promise<ApiResponse<UserSummary>> => {
    const res = await api.get<ApiResponse<UserSummary>>('/auth/me');
    return res.data;
  },

  logout: async (): Promise<void> => {
    try {
      await api.post('/auth/logout');
    } finally {
      localStorage.removeItem('token');
      localStorage.removeItem('user');
    }
  },

  forgotPassword: async (data: {
    step: number;
    usn?: string;
    day?: string;
    month?: string;
    year?: string;
    otp?: string;
    newPassword?: string;
    confirmPassword?: string;
  }): Promise<ApiResponse<string>> => {
    const res = await api.post<ApiResponse<string>>('/auth/forgot-password', data);
    return res.data;
  },
};

export const publicApi = {
  getTerms: async (): Promise<ApiResponse<TermItem[]>> => {
    const res = await api.get<ApiResponse<TermItem[]>>('/public/terms');
    return res.data;
  },

  getTermLinks: async (): Promise<ApiResponse<TermLinkItem[]>> => {
    const res = await api.get<ApiResponse<TermLinkItem[]>>('/public/term-links');
    return res.data;
  },

  getLoginNotice: async (): Promise<ApiResponse<NoticeItem | null>> => {
    const res = await api.get<ApiResponse<NoticeItem | null>>('/public/notices/login');
    return res.data;
  },

  getAllNotices: async (): Promise<ApiResponse<NoticeItem[]>> => {
    const res = await api.get<ApiResponse<NoticeItem[]>>('/public/notices');
    return res.data;
  },
};

export const parentApi = {
  getDashboard: async (studentId?: number, termId?: number): Promise<ApiResponse<any>> => {
    const res = await api.get('/parent/dashboard', { params: { studentId, termId } });
    return res.data;
  },

  getProfile: async (studentId?: number): Promise<ApiResponse<StudentProfile>> => {
    const res = await api.get<ApiResponse<StudentProfile>>('/parent/profile', {
      params: { studentId },
    });
    return res.data;
  },

  getAttendance: async (studentId?: number, termId?: number): Promise<ApiResponse<AttendanceData>> => {
    const res = await api.get<ApiResponse<AttendanceData>>('/parent/attendance', {
      params: { studentId, termId },
    });
    return res.data;
  },

  getCieMarks: async (studentId?: number, termId?: number): Promise<ApiResponse<CieMarksData>> => {
    const res = await api.get<ApiResponse<CieMarksData>>('/parent/cie', {
      params: { studentId, termId },
    });
    return res.data;
  },

  getResults: async (studentId?: number, termId?: number): Promise<ApiResponse<ResultsData>> => {
    const res = await api.get<ApiResponse<ResultsData>>('/parent/results', {
      params: { studentId, termId },
    });
    return res.data;
  },

  getTimetable: async (studentId?: number): Promise<ApiResponse<TimetableData>> => {
    const res = await api.get<ApiResponse<TimetableData>>('/parent/timetable', {
      params: { studentId },
    });
    return res.data;
  },

  getAnnouncements: async (termId?: number): Promise<ApiResponse<AnnouncementItem[]>> => {
    const res = await api.get<ApiResponse<AnnouncementItem[]>>('/parent/announcements', {
      params: { termId },
    });
    return res.data;
  },

  getFees: async (studentId?: number, termId?: number): Promise<ApiResponse<FeeData>> => {
    const res = await api.get<ApiResponse<FeeData>>('/parent/fees', {
      params: { studentId, termId },
    });
    return res.data;
  },

  changePassword: async (data: {
    currentPassword: string;
    newPassword: string;
    confirmPassword: string;
  }): Promise<ApiResponse<string>> => {
    const res = await api.post<ApiResponse<string>>('/parent/change-password', data);
    return res.data;
  },

  getSiblings: async (studentId?: number): Promise<ApiResponse<SiblingSummary[]>> => {
    const res = await api.get<ApiResponse<SiblingSummary[]>>('/parent/siblings', {
      params: { studentId },
    });
    return res.data;
  },

  getLeaveRequests: async (studentId?: number): Promise<ApiResponse<LeaveRequestItem[]>> => {
    const res = await api.get<ApiResponse<LeaveRequestItem[]>>('/parent/leave', {
      params: { studentId },
    });
    return res.data;
  },

  submitLeaveRequest: async (data: { startDate: string; endDate: string; reason: string }, studentId?: number): Promise<ApiResponse<LeaveRequestItem>> => {
    const res = await api.post<ApiResponse<LeaveRequestItem>>('/parent/leave', data, {
      params: { studentId },
    });
    return res.data;
  },

  getFeedback: async (studentId?: number): Promise<ApiResponse<FeedbackItem[]>> => {
    const res = await api.get<ApiResponse<FeedbackItem[]>>('/parent/feedback', {
      params: { studentId },
    });
    return res.data;
  },

  submitFeedback: async (data: { category: string; subject: string; message: string }, studentId?: number): Promise<ApiResponse<FeedbackItem>> => {
    const res = await api.post<ApiResponse<FeedbackItem>>('/parent/feedback', data, {
      params: { studentId },
    });
    return res.data;
  },

  getMentorAppointments: async (studentId?: number): Promise<ApiResponse<MentorAppointmentItem[]>> => {
    const res = await api.get<ApiResponse<MentorAppointmentItem[]>>('/parent/mentors/appointments', {
      params: { studentId },
    });
    return res.data;
  },

  bookMentorAppointment: async (data: Partial<MentorAppointmentItem>, studentId?: number): Promise<ApiResponse<MentorAppointmentItem>> => {
    const res = await api.post<ApiResponse<MentorAppointmentItem>>('/parent/mentors/appointments', data, {
      params: { studentId },
    });
    return res.data;
  },

  payFee: async (feeId: number, amount: number, mode?: string, studentId?: number): Promise<ApiResponse<PaymentItem>> => {
    const res = await api.post<ApiResponse<PaymentItem>>('/parent/fees/pay', null, {
      params: { feeId, amount, mode, studentId },
    });
    return res.data;
  },

  getCalendarEvents: async (termId?: number): Promise<ApiResponse<CalendarEventItem[]>> => {
    const res = await api.get<ApiResponse<CalendarEventItem[]>>('/calendar/events', {
      params: { termId },
    });
    return res.data;
  },

  getNotifications: async (): Promise<ApiResponse<NotificationItem[]>> => {
    const res = await api.get<ApiResponse<NotificationItem[]>>('/parent/notifications');
    return res.data;
  },

  markNotificationRead: async (id: number): Promise<ApiResponse<void>> => {
    const res = await api.put<ApiResponse<void>>(`/parent/notifications/${id}/read`);
    return res.data;
  },
};

export const adminApi = {
  getStats: async (): Promise<ApiResponse<AdminStatsData>> => {
    const res = await api.get<ApiResponse<AdminStatsData>>('/admin/stats');
    return res.data;
  },

  listStudents: async (search?: string, departmentId?: number): Promise<ApiResponse<StudentProfile[]>> => {
    const res = await api.get<ApiResponse<StudentProfile[]>>('/admin/students', {
      params: { search, departmentId },
    });
    return res.data;
  },

  updateNotice: async (id: number, data: { title: string; content: string; isLoginNotice?: boolean }): Promise<ApiResponse<any>> => {
    const res = await api.put(`/admin/notices/${id}`, data);
    return res.data;
  },

  updateTenantSettings: async (id: number, data: Record<string, string>): Promise<ApiResponse<any>> => {
    const res = await api.put(`/admin/tenant/${id}/settings`, data);
    return res.data;
  },

  updateTenantModule: async (id: number, data: Record<string, any>): Promise<ApiResponse<any>> => {
    const res = await api.put(`/admin/tenant/${id}/module`, data);
    return res.data;
  },

  updateRules: async (id: number, data: Record<string, any>): Promise<ApiResponse<any>> => {
    const res = await api.put(`/admin/tenant/${id}/rules`, data);
    return res.data;
  },

  getAuditLogs: async (): Promise<ApiResponse<any[]>> => {
    const res = await api.get('/admin/audit-logs');
    return res.data;
  },
};

export const tenantApi = {
  getConfig: async (slug?: string): Promise<ApiResponse<TenantConfig>> => {
    const res = await api.get<ApiResponse<TenantConfig>>('/tenant/config', {
      params: { slug },
      headers: slug ? { 'X-Tenant': slug } : {},
    });
    return res.data;
  },
  list: async (): Promise<ApiResponse<any[]>> => {
    const res = await api.get('/tenant/list');
    return res.data;
  },
};

export const staffApi = {
  getDashboard: async (): Promise<ApiResponse<any>> => {
    const res = await api.get('/staff/dashboard');
    return res.data;
  },
  getMentees: async (): Promise<ApiResponse<any[]>> => {
    const res = await api.get('/staff/mentees');
    return res.data;
  },
  getSubjectRoster: async (subjectId: number): Promise<ApiResponse<any[]>> => {
    const res = await api.get(`/staff/subjects/${subjectId}/roster`);
    return res.data;
  },
  markBulkAttendance: async (payload: {
    subjectId: number;
    date: string;
    reason?: string;
    entries: { studentId: number; status: string }[];
  }): Promise<ApiResponse<any>> => {
    const res = await api.post('/staff/attendance/bulk', payload);
    return res.data;
  },
  getSubjectMarks: async (subjectId: number): Promise<ApiResponse<any[]>> => {
    const res = await api.get(`/staff/subjects/${subjectId}/marks`);
    return res.data;
  },
  updateBulkMarks: async (payload: {
    subjectId: number;
    entries: { studentId: number; testName: string; maxMarks: number; marksObtained: number }[];
  }): Promise<ApiResponse<any>> => {
    const res = await api.post('/staff/marks/bulk', payload);
    return res.data;
  },
  postClassUpdate: async (payload: {
    subjectId: number;
    updateType: string;
    title: string;
    content: string;
  }): Promise<ApiResponse<any>> => {
    const res = await api.post('/staff/class-updates', payload);
    return res.data;
  },
  cancelOrRescheduleClass: async (payload: {
    subjectId: number;
    classDate: string;
    periodSlot?: string;
    status: string;
    reason: string;
    rescheduledDate?: string;
    rescheduledSlot?: string;
  }): Promise<ApiResponse<any>> => {
    const res = await api.post('/staff/class-cancellations', payload);
    return res.data;
  },
  getAbsenceReports: async (): Promise<ApiResponse<any[]>> => {
    const res = await api.get('/staff/absences');
    return res.data;
  },
  updateAbsenceReport: async (id: number, payload: { status?: string; remark?: string; escalated?: boolean }): Promise<ApiResponse<any>> => {
    const res = await api.patch(`/staff/absences/${id}`, payload);
    return res.data;
  },
  getWeakStudents: async (): Promise<ApiResponse<any[]>> => {
    const res = await api.get('/staff/weak-students');
    return res.data;
  },
  markCounseled: async (id: number, note: string): Promise<ApiResponse<any>> => {
    const res = await api.post(`/staff/weak-students/${id}/counsel`, { note });
    return res.data;
  },
  postAnnouncement: async (payload: { title: string; content: string; priority: string }): Promise<ApiResponse<any>> => {
    const res = await api.post('/staff/announcements', payload);
    return res.data;
  },
};

export const studentApi = {
  getProfile: async (): Promise<ApiResponse<StudentProfile>> => {
    const res = await api.get('/student/profile');
    return res.data;
  },
  getAttendance: async (termId?: number): Promise<ApiResponse<AttendanceData>> => {
    const res = await api.get('/student/attendance', { params: { termId } });
    return res.data;
  },
  getMarks: async (termId?: number): Promise<ApiResponse<CieMarksData>> => {
    const res = await api.get('/student/marks', { params: { termId } });
    return res.data;
  },
  getTimetable: async (): Promise<ApiResponse<TimetableData>> => {
    const res = await api.get('/student/timetable');
    return res.data;
  },
  getBunkCalculator: async (whatIfSkip = 0): Promise<ApiResponse<any>> => {
    const res = await api.get('/student/bunk-calculator', { params: { whatIfSkip } });
    return res.data;
  },
  getPolls: async (): Promise<ApiResponse<any[]>> => {
    const res = await api.get('/student/polls');
    return res.data;
  },
  createPoll: async (payload: { subjectId: number; question: string; targetDate: string }): Promise<ApiResponse<any>> => {
    const res = await api.post('/student/polls', payload);
    return res.data;
  },
  votePoll: async (pollId: number, vote: string): Promise<ApiResponse<any>> => {
    const res = await api.post(`/student/polls/${pollId}/vote`, { vote });
    return res.data;
  },
};

export const analyticsApi = {
  getStaffAnalytics: async (): Promise<ApiResponse<any>> => {
    const res = await api.get('/analytics/staff');
    return res.data;
  },
  getAdminAnalytics: async (): Promise<ApiResponse<any>> => {
    const res = await api.get('/analytics/admin');
    return res.data;
  },
};

export const facultySuiteApi = {
  getProfile: async (): Promise<ApiResponse<any>> => (await api.get('/staff/suite/profile')).data,
  getLessonPlan: async (subjectId: number): Promise<ApiResponse<any[]>> => (await api.get(`/staff/suite/subjects/${subjectId}/lesson-plan`)).data,
  markTopicCovered: async (topicId: number, remarks = ''): Promise<ApiResponse<any>> => (await api.post(`/staff/suite/lesson-plan/${topicId}/cover`, { remarks })).data,
  getCourseFiles: async (subjectId: number): Promise<ApiResponse<any[]>> => (await api.get(`/staff/suite/subjects/${subjectId}/course-files`)).data,
  getCoAttainment: async (subjectId: number): Promise<ApiResponse<any[]>> => (await api.get(`/staff/suite/subjects/${subjectId}/co-attainment`)).data,
  getAssignments: async (subjectId: number): Promise<ApiResponse<any[]>> => (await api.get(`/staff/suite/subjects/${subjectId}/assignments`)).data,
  createAssignment: async (subjectId: number, payload: { title: string; description: string; dueDate: string; maxMarks: number }): Promise<ApiResponse<any>> =>
    (await api.post(`/staff/suite/subjects/${subjectId}/assignments`, payload)).data,
  getExamDuties: async (): Promise<ApiResponse<any>> => (await api.get('/staff/suite/exam-duties')).data,
  getLeaveData: async (): Promise<ApiResponse<any>> => (await api.get('/staff/suite/leave')).data,
  applyLeave: async (payload: { leaveType: string; startDate: string; endDate: string; reason: string }): Promise<ApiResponse<any>> =>
    (await api.post('/staff/suite/leave', payload)).data,
  getFeedback: async (subjectId: number): Promise<ApiResponse<any>> => (await api.get(`/staff/suite/subjects/${subjectId}/feedback`)).data,
};

export const insightsApi = {
  getOverview: async (studentId?: number): Promise<ApiResponse<any>> =>
    (await api.get('/student/insights/overview', { params: { studentId } })).data,
  getProctorship: async (studentId?: number): Promise<ApiResponse<any>> =>
    (await api.get('/student/insights/proctorship', { params: { studentId } })).data,
  getLessonPlan: async (subjectId: number): Promise<ApiResponse<any>> =>
    (await api.get(`/student/insights/lesson-plan/${subjectId}`)).data,
  getRegistration: async (studentId?: number): Promise<ApiResponse<any[]>> =>
    (await api.get('/student/insights/registration', { params: { studentId } })).data,
};

export default api;
