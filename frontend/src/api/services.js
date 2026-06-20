import api from './axios'

const unwrap = (res) => {
  const body = res?.data
  if (!body || body.success === false) {
    throw new Error(body?.message || 'Request failed')
  }
  return body.data
}

export const authApi = {
  login: (data) => api.post('/auth/login', data).then(unwrap),
  register: (data) => api.post('/auth/register', data).then(unwrap),
}

export const userApi = {
  me: () => api.get('/users/me').then(unwrap),
  updateProfile: (data) => api.put('/users/me', data).then(unwrap),
  list: (params) => api.get('/users', { params }).then(unwrap),
}

export const projectApi = {
  list: (params) => api.get('/projects', { params }).then(unwrap),
  get: (id) => api.get(`/projects/${id}`).then(unwrap),
  create: (data) => api.post('/projects', data).then(unwrap),
  update: (id, data) => api.put(`/projects/${id}`, data).then(unwrap),
  archive: (id) => api.post(`/projects/${id}/archive`).then(unwrap),
  delete: (id) => api.delete(`/projects/${id}`).then(unwrap),
  addMember: (projectId, userId) => api.post(`/projects/${projectId}/members/${userId}`).then(unwrap),
  removeMember: (projectId, userId) => api.delete(`/projects/${projectId}/members/${userId}`).then(unwrap),
}

export const taskApi = {
  listByProject: (projectId, params) => api.get(`/tasks/project/${projectId}`, { params }).then(unwrap),
  myTasks: (params) => api.get('/tasks/my', { params }).then(unwrap),
  get: (id) => api.get(`/tasks/${id}`).then(unwrap),
  create: (data) => api.post('/tasks', data).then(unwrap),
  update: (id, data) => api.put(`/tasks/${id}`, data).then(unwrap),
  updateStatus: (id, data) => api.patch(`/tasks/${id}/status`, data).then(unwrap),
  delete: (id) => api.delete(`/tasks/${id}`).then(unwrap),
}

export const commentApi = {
  list: (taskId, params) => api.get(`/tasks/${taskId}/comments`, { params }).then(unwrap),
  add: (taskId, data) => api.post(`/tasks/${taskId}/comments`, data).then(unwrap),
}

export const attachmentApi = {
  list: (taskId) => api.get(`/tasks/${taskId}/attachments`).then(unwrap),
  upload: (taskId, file) => {
    const form = new FormData()
    form.append('file', file)
    return api.post(`/tasks/${taskId}/attachments`, form, {
      headers: { 'Content-Type': 'multipart/form-data' },
    }).then(unwrap)
  },
}

export const notificationApi = {
  list: (params) => api.get('/notifications', { params }).then(unwrap),
  unreadCount: () => api.get('/notifications/unread-count').then(unwrap),
  markRead: (id) => api.patch(`/notifications/${id}/read`).then(unwrap),
  markAllRead: () => api.patch('/notifications/read-all').then(unwrap),
}

export const analyticsApi = {
  dashboard: () => api.get('/analytics/dashboard').then(unwrap),
  team: () => api.get('/analytics/team').then(unwrap),
}

export const workflowApi = {
  list: () => api.get('/workflows/rules').then(unwrap),
  create: (data) => api.post('/workflows/rules', data).then(unwrap),
  update: (id, data) => api.put(`/workflows/rules/${id}`, data).then(unwrap),
  delete: (id) => api.delete(`/workflows/rules/${id}`).then(unwrap),
}

export const adminApi = {
  listUsers: () => api.get('/admin/users').then(unwrap),
  updateRole: (id, role) => api.patch(`/admin/users/${id}/role`, { role }).then(unwrap),
  suspend: (id) => api.patch(`/admin/users/${id}/suspend`).then(unwrap),
  activate: (id) => api.patch(`/admin/users/${id}/activate`).then(unwrap),
  auditLogs: (params) => api.get('/admin/audit-logs', { params }).then(unwrap),
  platformAnalytics: () => api.get('/admin/analytics/platform').then(unwrap),
  getSettings: () => api.get('/admin/settings').then(unwrap),
  updateSetting: (key, value) => api.put(`/admin/settings/${key}`, { value }).then(unwrap),
}
