import { api } from './apiClient'

export const catalogApi = {
  categories: (query) => api.get('/categories', query),
  createCategory: (body) => api.post('/categories', body),
  updateCategory: (id, body) => api.put(`/categories/${id}`, body),
  deleteCategory: (id) => api.delete(`/categories/${id}`),
  products: (query) => api.get('/products', query),
  product: (id) => api.get(`/products/${id}`),
  createProduct: (body) => api.post('/products', body),
  updateProduct: (id, body) => api.put(`/products/${id}`, body),
  setProductStatus: (id, active) => api.patch(`/products/${id}/status`, { active }),
}

export const inventoryApi = {
  warehouses: (query) => api.get('/warehouses', query),
  createWarehouse: (body) => api.post('/warehouses', body),
  balances: (query) => api.get('/inventory/balances', query),
  movements: (query) => api.get('/inventory/movements', query),
  lowStock: (warehouseId) => api.get('/inventory/low-stock', { warehouseId }),
  recordMovement: (body) => api.post('/inventory/movements', body),
  transfer: (body) => api.post('/inventory/transfers', body),
}

export const salesApi = {
  list: (query) => api.get('/sales', query),
  get: (id) => api.get(`/sales/${id}`),
  create: (body) => api.post('/sales', body),
  addItem: (id, body) => api.post(`/sales/${id}/items`, body),
  updateItem: (id, itemId, body) => api.patch(`/sales/${id}/items/${itemId}`, body),
  removeItem: (id, itemId) => api.delete(`/sales/${id}/items/${itemId}`),
  applyDiscount: (id, discountAmount) => api.put(`/sales/${id}/discount`, { discountAmount }),
  attachCustomer: (id, customerId) => api.patch(`/sales/${id}/customer?customerId=${customerId}`),
  confirm: (id) => api.post(`/sales/${id}/confirm`),
  cancel: (id) => api.post(`/sales/${id}/cancel`),
  receipt: (id) => api.get(`/sales/${id}/receipt`),
  payments: (id) => api.get(`/sales/${id}/payments`),
  addPayment: (id, body) => api.post(`/sales/${id}/payments`, body),
  sync: (sales) => api.post('/sales/sync', { sales }),
}

export const customerApi = {
  list: (query) => api.get('/customers', query),
  get: (id) => api.get(`/customers/${id}`),
  create: (body) => api.post('/customers', body),
  update: (id, body) => api.put(`/customers/${id}`, body),
  setStatus: (id, active) => api.patch(`/customers/${id}/status?active=${active}`),
  account: (id) => api.get(`/customers/${id}/account`),
  payments: (id) => api.get(`/customers/${id}/payments`),
}

export const supplierApi = {
  list: (query) => api.get('/suppliers', query),
  create: (body) => api.post('/suppliers', body),
  update: (id, body) => api.put(`/suppliers/${id}`, body),
  setStatus: (id, active) => api.patch(`/suppliers/${id}/status?active=${active}`),
}

export const purchaseApi = {
  list: (query) => api.get('/purchases', query),
  get: (id) => api.get(`/purchases/${id}`),
  create: (body) => api.post('/purchases', body),
  order: (id) => api.post(`/purchases/${id}/order`),
  cancel: (id) => api.post(`/purchases/${id}/cancel`),
  receive: (id, body) => api.post(`/purchases/${id}/receipts`, body),
  receipts: (id) => api.get(`/purchases/${id}/receipts`),
}

export const returnApi = {
  list: (query) => api.get('/returns', query),
  get: (id) => api.get(`/returns/${id}`),
  create: (saleId, body) => api.post(`/returns/sales/${saleId}`, body),
  approve: (id, body) => api.post(`/returns/${id}/approve`, body),
  reject: (id, notes) => api.post(`/returns/${id}/reject`, { notes }),
  complete: (id) => api.post(`/returns/${id}/complete`),
}

export const reportApi = {
  salesSummary: (query) => api.get('/reports/sales-summary', query),
  salesByDay: (query) => api.get('/reports/sales-by-day', query),
  inventory: () => api.get('/reports/inventory'),
  purchasesSummary: (query) => api.get('/reports/purchases-summary', query),
  grossProfit: (query) => api.get('/reports/gross-profit', query),
  returnsSummary: (query) => api.get('/reports/returns-summary', query),
  dashboard: () => api.get('/reports/dashboard'),
}

export const settingsApi = {
  list: () => api.get('/settings'),
  update: (key, value) => api.put(`/settings/${key}`, { value }),
  auditLogs: (query) => api.get('/audit-logs', query),
}

export const userApi = {
  list: (query) => api.get('/users', query),
  create: (body) => api.post('/users', body),
  update: (id, body) => api.put(`/users/${id}`, body),
  setStatus: (id, active) => api.patch(`/users/${id}/status`, { active }),
  changePassword: (id, password) => api.patch(`/users/${id}/password`, { password }),
}
