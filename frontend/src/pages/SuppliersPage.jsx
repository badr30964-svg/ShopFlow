import { useState } from 'react'
import DataTable from '../components/DataTable'
import ErrorBanner from '../components/ErrorBanner'
import Field from '../components/Field'
import PageHeader from '../components/PageHeader'
import { useApiData } from '../hooks/useApiData'
import { supplierApi } from '../services/shopService'

export default function SuppliersPage() {
  const [search, setSearch] = useState('')
  const [form, setForm] = useState({ name: '', phone: '', email: '', address: '' })
  const [error, setError] = useState('')

  const suppliers = useApiData(() => supplierApi.list({ search, size: 50 }), [search])

  const createSupplier = async (event) => {
    event.preventDefault()
    setError('')
    try {
      await supplierApi.create({
        name: form.name.trim(),
        phone: form.phone.trim() || null,
        email: form.email.trim() || null,
        address: form.address.trim() || null,
      })
      setForm({ name: '', phone: '', email: '', address: '' })
      suppliers.reload()
    } catch (apiError) {
      setError(apiError.message)
    }
  }

  const toggleStatus = async (row) => {
    setError('')
    try {
      await supplierApi.setStatus(row.id, !row.active)
      suppliers.reload()
    } catch (apiError) {
      setError(apiError.message)
    }
  }

  const columns = [
    { key: 'name', header: 'Supplier' },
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
        <button type="button" className="secondary" onClick={() => toggleStatus(row)}>
          {row.active ? 'Deactivate' : 'Activate'}
        </button>
      ),
    },
  ]

  return (
    <>
      <PageHeader
        title="Suppliers"
        description="Suppliers you buy stock from."
        actions={
          <input
            placeholder="Search suppliers"
            value={search}
            onChange={(event) => setSearch(event.target.value)}
          />
        }
      />
      <ErrorBanner message={error || suppliers.error} />

      <form className="card form-row" onSubmit={createSupplier}>
        <Field label="Name">
          <input
            value={form.name}
            onChange={(event) => setForm({ ...form, name: event.target.value })}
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
        <Field label="Address">
          <input
            value={form.address}
            onChange={(event) => setForm({ ...form, address: event.target.value })}
          />
        </Field>
        <button type="submit">Add supplier</button>
      </form>

      <section className="card">
        <DataTable columns={columns} rows={suppliers.data?.content} />
      </section>
    </>
  )
}
