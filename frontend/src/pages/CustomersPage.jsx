import { useState } from 'react'
import DataTable from '../components/DataTable'
import ErrorBanner from '../components/ErrorBanner'
import Field from '../components/Field'
import Money from '../components/Money'
import PageHeader from '../components/PageHeader'
import { useAuth } from '../auth/useAuth'
import { useApiData } from '../hooks/useApiData'
import { customerApi } from '../services/shopService'

export default function CustomersPage() {
  const { isManager } = useAuth()
  const [search, setSearch] = useState('')
  const [form, setForm] = useState({ fullName: '', phone: '', email: '' })
  const [account, setAccount] = useState(null)
  const [error, setError] = useState('')

  const customers = useApiData(() => customerApi.list({ search, size: 50 }), [search])

  const createCustomer = async (event) => {
    event.preventDefault()
    setError('')
    try {
      await customerApi.create({
        fullName: form.fullName.trim(),
        phone: form.phone.trim() || null,
        email: form.email.trim() || null,
      })
      setForm({ fullName: '', phone: '', email: '' })
      customers.reload()
    } catch (apiError) {
      setError(apiError.message)
    }
  }

  const openAccount = async (row) => {
    setError('')
    try {
      setAccount(await customerApi.account(row.id))
    } catch (apiError) {
      setError(apiError.message)
    }
  }

  const toggleStatus = async (row) => {
    setError('')
    try {
      await customerApi.setStatus(row.id, !row.active)
      customers.reload()
    } catch (apiError) {
      setError(apiError.message)
    }
  }

  const columns = [
    { key: 'fullName', header: 'Customer' },
    { key: 'phone', header: 'Phone', render: (row) => row.phone ?? '-' },
    { key: 'email', header: 'Email', render: (row) => row.email ?? '-' },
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
      render: (row) => (
        <span className="page-actions">
          <button type="button" className="secondary" onClick={() => openAccount(row)}>
            Account
          </button>
          {isManager ? (
            <button type="button" className="secondary" onClick={() => toggleStatus(row)}>
              {row.active ? 'Deactivate' : 'Activate'}
            </button>
          ) : null}
        </span>
      ),
    },
  ]

  return (
    <>
      <PageHeader
        title="Customers"
        description="Customer records, balances and payment history."
        actions={
          <input
            placeholder="Search by name or phone"
            value={search}
            onChange={(event) => setSearch(event.target.value)}
          />
        }
      />
      <ErrorBanner message={error || customers.error} />

      <form className="card form-row" onSubmit={createCustomer}>
        <Field label="Full name">
          <input
            value={form.fullName}
            onChange={(event) => setForm({ ...form, fullName: event.target.value })}
            required
          />
        </Field>
        <Field label="Phone">
          <input
            value={form.phone}
            onChange={(event) => setForm({ ...form, phone: event.target.value })}
          />
        </Field>
        <Field label="Email">
          <input
            type="email"
            value={form.email}
            onChange={(event) => setForm({ ...form, email: event.target.value })}
          />
        </Field>
        <button type="submit">Add customer</button>
      </form>

      <section className="card">
        <DataTable columns={columns} rows={customers.data?.content} />
      </section>

      {account ? (
        <section className="card">
          <h2>{account.fullName}</h2>
          <div className="cards">
            <article className="card stat">
              <span>Completed sales</span>
              <strong>{account.completedSales}</strong>
            </article>
            <article className="card stat">
              <span>Total sales</span>
              <strong>
                <Money value={account.totalSales} />
              </strong>
            </article>
            <article className="card stat">
              <span>Total paid</span>
              <strong>
                <Money value={account.totalPaid} />
              </strong>
            </article>
            <article className="card stat">
              <span>Outstanding</span>
              <strong>
                <Money value={account.outstandingBalance} />
              </strong>
            </article>
          </div>
        </section>
      ) : null}
    </>
  )
}
