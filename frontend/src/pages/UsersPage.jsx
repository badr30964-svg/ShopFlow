import { useState } from 'react'
import DataTable from '../components/DataTable'
import ErrorBanner from '../components/ErrorBanner'
import Field from '../components/Field'
import PageHeader from '../components/PageHeader'
import { useAuth } from '../auth/useAuth'
import { useApiData } from '../hooks/useApiData'
import { userApi } from '../services/shopService'

const EMPTY_FORM = { fullName: '', email: '', password: '', role: 'CASHIER' }

export default function UsersPage() {
  const { user } = useAuth()
  const [form, setForm] = useState(EMPTY_FORM)
  const [error, setError] = useState('')
  const users = useApiData(() => userApi.list({ size: 50 }), [])

  const createUser = async (event) => {
    event.preventDefault()
    setError('')
    try {
      await userApi.create({
        fullName: form.fullName.trim(),
        email: form.email.trim(),
        password: form.password,
        role: form.role,
      })
      setForm(EMPTY_FORM)
      users.reload()
    } catch (apiError) {
      setError(apiError.message)
    }
  }

  const toggleStatus = async (row) => {
    setError('')
    try {
      await userApi.setStatus(row.id, !row.active)
      users.reload()
    } catch (apiError) {
      setError(apiError.message)
    }
  }

  const columns = [
    { key: 'fullName', header: 'Name' },
    { key: 'email', header: 'Email' },
    { key: 'role', header: 'Role' },
    {
      key: 'active',
      header: 'Status',
      render: (row) => (
        <span className={`badge badge-${row.active ? 'positive' : 'negative'}`}>
          {row.active ? 'Active' : 'Inactive'}
        </span>
      ),
    },
    {
      key: 'actions',
      header: '',
      render: (row) =>
        row.id === user?.id ? (
          <span className="muted">You</span>
        ) : (
          <button type="button" className="secondary" onClick={() => toggleStatus(row)}>
            {row.active ? 'Deactivate' : 'Activate'}
          </button>
        ),
    },
  ]

  return (
    <>
      <PageHeader
        title="Users"
        description="Managers and cashiers who can sign in to ShopFlow."
      />
      <ErrorBanner message={error || users.error} />

      <form className="card" onSubmit={createUser}>
        <h2>New user</h2>
        <div className="form-grid">
          <Field label="Full name">
            <input
              value={form.fullName}
              onChange={(event) => setForm({ ...form, fullName: event.target.value })}
              required
            />
          </Field>
          <Field label="Email">
            <input
              type="email"
              value={form.email}
              onChange={(event) => setForm({ ...form, email: event.target.value })}
              required
            />
          </Field>
          <Field label="Password" hint="At least 8 characters">
            <input
              type="password"
              value={form.password}
              onChange={(event) => setForm({ ...form, password: event.target.value })}
              minLength={8}
              required
            />
          </Field>
          <Field label="Role">
            <select
              value={form.role}
              onChange={(event) => setForm({ ...form, role: event.target.value })}
            >
              <option value="CASHIER">Cashier</option>
              <option value="MANAGER">Manager</option>
            </select>
          </Field>
        </div>
        <div className="page-actions" style={{ marginTop: 12 }}>
          <button type="submit">Create user</button>
        </div>
      </form>

      <section className="card">
        <DataTable columns={columns} rows={users.data?.content} />
      </section>
    </>
  )
}
