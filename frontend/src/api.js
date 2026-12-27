// Thin wrapper around the Expense Tracker API.
// The API key is the same dev key the backend uses by default; in a real
// deployment this would come from the user's own login (see Day 1 JWT
// starter) instead of a shared key in the client.
const API_KEY = import.meta.env.VITE_API_KEY || 'dev-secret-key-change-me';

async function request(path, options = {}) {
  const response = await fetch(path, {
    ...options,
    headers: {
      'X-API-Key': API_KEY,
      'Content-Type': 'application/json',
      ...(options.headers || {}),
    },
  });
  if (!response.ok) {
    const problem = await response.json().catch(() => ({}));
    throw new Error(problem.detail || `Request failed: ${response.status}`);
  }
  if (response.status === 204) {
    return null;
  }
  return response.json();
}

export const api = {
  listCategories: () => request('/api/v1/categories'),
  createCategory: (data) =>
    request('/api/v1/categories', { method: 'POST', body: JSON.stringify(data) }),
  updateCategory: (id, data) =>
    request(`/api/v1/categories/${id}`, { method: 'PUT', body: JSON.stringify(data) }),
  deleteCategory: (id) => request(`/api/v1/categories/${id}`, { method: 'DELETE' }),

  listExpenses: (params = {}) => {
    const query = new URLSearchParams(params).toString();
    return request(`/api/v1/expenses${query ? `?${query}` : ''}`);
  },
  createExpense: (data) =>
    request('/api/v1/expenses', { method: 'POST', body: JSON.stringify(data) }),
  deleteExpense: (id) => request(`/api/v1/expenses/${id}`, { method: 'DELETE' }),

  monthlySummary: (year, month) =>
    request(`/api/v1/summary/monthly?year=${year}&month=${month}`),
  budgetAlerts: (year, month) =>
    request(`/api/v1/summary/budgets?year=${year}&month=${month}`),

  // CSV download: the browser saves the file directly.
  exportCsvUrl: (year, month) => `/api/v1/expenses/export?year=${year}&month=${month}`,
};
