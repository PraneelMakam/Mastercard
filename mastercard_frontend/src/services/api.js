import axios from 'axios';

const API_BASE_URL = process.env.REACT_APP_API_URL || 'http://localhost:8080/api';

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Add token interceptor
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

export const caseService = {
  getAll: (params) => api.get('/cases', { params }),
  getById: (id) => api.get(`/cases/${id}`),
  create: (data) => api.post('/cases', data),
  update: (id, data) => api.put(`/cases/${id}`, data),
  changeStatus: (id, status, comment) => api.patch(`/cases/${id}/status`, { status, comment }),
  assign: (id, assigneeUserId, assignedByUserId, comment) => 
    api.patch(`/cases/${id}/assign`, { assigneeUserId, assignedByUserId, comment }),
  addNote: (id, authorUserId, text, visibility) => 
    api.post(`/cases/${id}/notes`, { authorUserId, text, visibility }),
  openFromTransaction: (transactionId, caseType, priority) =>
    api.post(`/cases/from-transaction/${transactionId}`, { caseType, priority }),
};

export const transactionService = {
  getAll: (params) => api.get('/transactions', { params }),
  getById: (id) => api.get(`/transactions/${id}`),
};

export default api;

