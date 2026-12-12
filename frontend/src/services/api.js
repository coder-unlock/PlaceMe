import axios from 'axios';

const api = axios.create({ baseURL: '/api' });

api.interceptors.request.use((cfg) => {
  const t = localStorage.getItem('token');
  if (t) cfg.headers.Authorization = `Bearer ${t}`;
  return cfg;
});

export default api;

export const notifyAuthChanged = () => {
  window.dispatchEvent(new Event('placeme-auth-changed'));
};

export const auth = {
  login: (body) => api.post('/auth/login', body).then(r => r.data),
  signup: (body) => api.post('/auth/signup', body).then(r => r.data),
};

export const jobs = {
  list: () => api.get('/jobs').then(r => r.data),
  get: (id) => api.get(`/jobs/${id}`).then(r => r.data),
  create: (body) => api.post('/jobs', body).then(r => r.data),
};

export const applications = {
  apply: (jobId) => api.post('/applications', { jobId }).then(r => r.data),
  mine: () => api.get('/applications/mine').then(r => r.data),
  forJob: (jobId) => api.get(`/applications/job/${jobId}`).then(r => r.data),
};

export const notifications = {
  list: () => api.get('/notifications').then(r => r.data),
  unreadCount: () => api.get('/notifications/unread-count').then(r => r.data),
  markRead: (id) => api.put(`/notifications/${id}/read`).then(r => r.data),
  markAllRead: () => api.put('/notifications/read-all').then(r => r.data),
};
