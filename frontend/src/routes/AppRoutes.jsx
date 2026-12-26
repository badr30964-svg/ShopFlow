import { Navigate, Route, Routes } from 'react-router-dom'
import { useAuth } from '../auth/useAuth'
import AppLayout from '../layouts/AppLayout'
import LoginPage from '../pages/LoginPage'
import DashboardPage from '../pages/DashboardPage'
import PosPage from '../pages/PosPage'
import SalesPage from '../pages/SalesPage'
import ProductsPage from '../pages/ProductsPage'
import InventoryPage from '../pages/InventoryPage'
import CustomersPage from '../pages/CustomersPage'
import SuppliersPage from '../pages/SuppliersPage'
import PurchasesPage from '../pages/PurchasesPage'
import ReturnsPage from '../pages/ReturnsPage'
import ReportsPage from '../pages/ReportsPage'
import SettingsPage from '../pages/SettingsPage'
import UsersPage from '../pages/UsersPage'

function RequireAuth({ children }) {
  const { isAuthenticated } = useAuth()
  if (!isAuthenticated) {
    return <Navigate to="/login" replace />
  }
  return children
}

function RequireManager({ children }) {
  const { isManager } = useAuth()
  if (!isManager) {
    return <Navigate to="/pos" replace />
  }
  return children
}

export default function AppRoutes() {
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />
      <Route
        element={
          <RequireAuth>
            <AppLayout />
          </RequireAuth>
        }
      >
        <Route
          index
          element={
            <RequireManager>
              <DashboardPage />
            </RequireManager>
          }
        />
        <Route path="pos" element={<PosPage />} />
        <Route path="sales" element={<SalesPage />} />
        <Route path="products" element={<ProductsPage />} />
        <Route path="inventory" element={<InventoryPage />} />
        <Route path="customers" element={<CustomersPage />} />
        <Route
          path="suppliers"
          element={
            <RequireManager>
              <SuppliersPage />
            </RequireManager>
          }
        />
        <Route
          path="purchases"
          element={
            <RequireManager>
              <PurchasesPage />
            </RequireManager>
          }
        />
        <Route path="returns" element={<ReturnsPage />} />
        <Route
          path="reports"
          element={
            <RequireManager>
              <ReportsPage />
            </RequireManager>
          }
        />
        <Route
          path="settings"
          element={
            <RequireManager>
              <SettingsPage />
            </RequireManager>
          }
        />
        <Route
          path="users"
          element={
            <RequireManager>
              <UsersPage />
            </RequireManager>
          }
        />
      </Route>
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  )
}
