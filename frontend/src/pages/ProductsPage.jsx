import { useState } from 'react'
import DataTable from '../components/DataTable'
import ErrorBanner from '../components/ErrorBanner'
import Field from '../components/Field'
import Money from '../components/Money'
import PageHeader from '../components/PageHeader'
import ActiveBadge from '../components/ActiveBadge'
import { useAuth } from '../auth/useAuth'
import { useApiData } from '../hooks/useApiData'
import { catalogApi } from '../services/shopService'

const EMPTY_FORM = {
  sku: '',
  name: '',
  categoryId: '',
  sellingPrice: '',
  costPrice: '',
  minStockLevel: '0',
}

export default function ProductsPage() {
  const { isManager } = useAuth()
  const [search, setSearch] = useState('')
  const [form, setForm] = useState(EMPTY_FORM)
  const [editingId, setEditingId] = useState(null)
  const [error, setError] = useState('')

  const products = useApiData(
    () => catalogApi.products({ search, size: 50, sortBy: 'name' }),
    [search],
  )
  const categories = useApiData(() => catalogApi.categories({ size: 100 }), [])

  const handleSubmit = async (event) => {
    event.preventDefault()
    setError('')
    const payload = {
      sku: form.sku.trim(),
      name: form.name.trim(),
      categoryId: form.categoryId ? Number(form.categoryId) : null,
      sellingPrice: Number(form.sellingPrice),
      costPrice: Number(form.costPrice),
      minStockLevel: Number(form.minStockLevel),
    }
    try {
      if (editingId) {
        await catalogApi.updateProduct(editingId, payload)
      } else {
        await catalogApi.createProduct(payload)
      }
      setForm(EMPTY_FORM)
      setEditingId(null)
      products.reload()
    } catch (apiError) {
      setError(apiError.message)
    }
  }

  const startEdit = (product) => {
    setEditingId(product.id)
    setForm({
      sku: product.sku,
      name: product.name,
      categoryId: product.category?.id ?? '',
      sellingPrice: String(product.sellingPrice),
      costPrice: String(product.costPrice),
      minStockLevel: String(product.minStockLevel),
    })
  }

  const toggleStatus = async (product) => {
    setError('')
    try {
      await catalogApi.setProductStatus(product.id, !product.active)
      products.reload()
    } catch (apiError) {
      setError(apiError.message)
    }
  }

  const addCategory = async (event) => {
    event.preventDefault()
    const input = event.target.elements.categoryName
    const name = input.value.trim()
    if (!name) {
      return
    }
    setError('')
    try {
      await catalogApi.createCategory({ name })
      input.value = ''
      categories.reload()
    } catch (apiError) {
      setError(apiError.message)
    }
  }

  const columns = [
    { key: 'sku', header: 'SKU' },
    { key: 'name', header: 'Product' },
    { key: 'category', header: 'Category', render: (row) => row.category?.name ?? '-' },
    { key: 'sellingPrice', header: 'Selling', render: (row) => <Money value={row.sellingPrice} /> },
    { key: 'costPrice', header: 'Cost', render: (row) => <Money value={row.costPrice} /> },
    {
      key: 'minStockLevel',
      header: 'Min stock',
      render: (row) => Number(row.minStockLevel).toFixed(2),
    },
    {
      key: 'active',
      header: 'Status',
      render: (row) => <ActiveBadge active={row.active} />,
    },
  ]

  if (isManager) {
    columns.push({
      key: 'actions',
      header: '',
      render: (row) => (
        <span className="page-actions">
          <button type="button" className="secondary" onClick={() => startEdit(row)}>
            Edit
          </button>
          <button type="button" className="secondary" onClick={() => toggleStatus(row)}>
            {row.active ? 'Deactivate' : 'Activate'}
          </button>
        </span>
      ),
    })
  }

  return (
    <>
      <PageHeader
        title="Products"
        description="Catalogue, prices and minimum stock levels."
        actions={
          <input
            className="filter-input"
            placeholder="Search by name or SKU"
            value={search}
            onChange={(event) => setSearch(event.target.value)}
          />
        }
      />
      <ErrorBanner message={error || products.error || categories.error} />

      {isManager ? (
        <form className="card" onSubmit={handleSubmit}>
          <h2>{editingId ? 'Edit product' : 'New product'}</h2>
          <div className="form-grid">
            <Field label="SKU">
              <input
                value={form.sku}
                onChange={(event) => setForm({ ...form, sku: event.target.value })}
                required
                disabled={Boolean(editingId)}
              />
            </Field>
            <Field label="Name">
              <input
                value={form.name}
                onChange={(event) => setForm({ ...form, name: event.target.value })}
                required
              />
            </Field>
            <Field label="Category">
              <select
                value={form.categoryId}
                onChange={(event) => setForm({ ...form, categoryId: event.target.value })}
              >
                <option value="">No category</option>
                {(categories.data?.content ?? []).map((category) => (
                  <option key={category.id} value={category.id}>
                    {category.name}
                  </option>
                ))}
              </select>
            </Field>
            <Field label="Selling price">
              <input
                type="number"
                step="0.01"
                min="0"
                value={form.sellingPrice}
                onChange={(event) => setForm({ ...form, sellingPrice: event.target.value })}
                required
              />
            </Field>
            <Field label="Cost price">
              <input
                type="number"
                step="0.01"
                min="0"
                value={form.costPrice}
                onChange={(event) => setForm({ ...form, costPrice: event.target.value })}
                required
              />
            </Field>
            <Field label="Minimum stock">
              <input
                type="number"
                step="0.01"
                min="0"
                value={form.minStockLevel}
                onChange={(event) => setForm({ ...form, minStockLevel: event.target.value })}
              />
            </Field>
          </div>
          <div className="page-actions" style={{ marginTop: 12 }}>
            <button type="submit">{editingId ? 'Save changes' : 'Create product'}</button>
            {editingId ? (
              <button
                type="button"
                className="secondary"
                onClick={() => {
                  setEditingId(null)
                  setForm(EMPTY_FORM)
                }}
              >
                Cancel
              </button>
            ) : null}
          </div>
        </form>
      ) : null}

      <section className="card">
        {products.loading ? <p className="muted">Loading products...</p> : null}
        <DataTable columns={columns} rows={products.data?.content} />
      </section>

      {isManager ? (
        <section className="card">
          <h2>Categories</h2>
          <form className="form-row" onSubmit={addCategory}>
            <Field label="New category">
              <input name="categoryName" placeholder="Category name" />
            </Field>
            <button type="submit">Add category</button>
          </form>
          <div className="form-row" style={{ marginTop: 12 }}>
            {(categories.data?.content ?? []).map((category) => (
              <span key={category.id} className="badge badge-neutral">
                {category.name}
              </span>
            ))}
          </div>
        </section>
      ) : null}
    </>
  )
}
