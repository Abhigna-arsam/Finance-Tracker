import api from './api';

export const dashboardService = {
  getDashboard: async () => {
    const response = await api.get('/dashboard');
    return response.data;
  },
};

export const incomeService = {
  getAll: async () => {
    const response = await api.get('/incomes');
    return response.data;
  },

  add: async (data) => {
    const response = await api.post('/incomes', data);
    return response.data;
  },

  delete: async (id) => {
    const response = await api.delete(`/incomes/${id}`);
    return response.data;
  },

  exportExcel: () => {
    const token = localStorage.getItem('token');
    const url = `${process.env.REACT_APP_API_BASE_URL || 'http://localhost:8080/api'}/reports/income/export`;
    const link = document.createElement('a');
    link.href = url;
    link.setAttribute('download', 'income-report.xlsx');
    // For authenticated download we need to fetch with token
    fetch(url, { headers: { Authorization: `Bearer ${token}` } })
      .then((res) => res.blob())
      .then((blob) => {
        const blobUrl = window.URL.createObjectURL(blob);
        link.href = blobUrl;
        document.body.appendChild(link);
        link.click();
        link.remove();
        window.URL.revokeObjectURL(blobUrl);
      });
  },
};

export const expenseService = {
  getAll: async () => {
    const response = await api.get('/expenses');
    return response.data;
  },

  add: async (data) => {
    const response = await api.post('/expenses', data);
    return response.data;
  },

  delete: async (id) => {
    const response = await api.delete(`/expenses/${id}`);
    return response.data;
  },

  exportExcel: () => {
    const token = localStorage.getItem('token');
    const url = `${process.env.REACT_APP_API_BASE_URL || 'http://localhost:8080/api'}/reports/expense/export`;
    const link = document.createElement('a');
    fetch(url, { headers: { Authorization: `Bearer ${token}` } })
      .then((res) => res.blob())
      .then((blob) => {
        const blobUrl = window.URL.createObjectURL(blob);
        link.href = blobUrl;
        link.setAttribute('download', 'expense-report.xlsx');
        document.body.appendChild(link);
        link.click();
        link.remove();
        window.URL.revokeObjectURL(blobUrl);
      });
  },
};
