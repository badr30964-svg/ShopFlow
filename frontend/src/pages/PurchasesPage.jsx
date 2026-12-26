import { useState } from 'react'
import DataTable from '../components/DataTable'
import ErrorBanner from '../components/ErrorBanner'
import Field from '../components/Field'
import Money from '../components/Money'
import PageHeader from '../components/PageHeader'
import StatusBadge from '../components/StatusBadge'
import { useApiData } from '../hooks/useApiData'
import { catalogApi, inventoryApi, purchaseApi, supplierApi } from '../services/shopService'

export default function PurchasesPage() {
  const [form, setForm] = useState({
    supplierId: '',
    warehouseId: '',
    productId: '',
    quantity: '',
    unitCost: '',
  })
  const [error, setError] = useState('')

  const purchases = useApiData(() => purchaseApi.list({ size: 50 }), [])
  const suppliers = useApiData(() => supplierApi.list({ size: 100 }), [])
  const warehouses = useApiData(() => inventoryApi.warehouses({ size: 100 }), [])
  const products = useApiData(() => catalogApi.products({ size: 100 }), [])

  const createPurchase = async (event) => {
    event.preventDefault()
    setError('')
    try {
      await purchaseApi.create({
        supplierId: Number(form.supplierId),
        warehouseId: Number(form.warehouseId),
        items: [
          {
            productId: Number(form.productId),
            quantity: Number(form.quantity),
            unitCost: Number(form.unitCost),
          },
        ],
      })
      setForm({ ...form, productId: '', quantity: '', unitCost: '' })
      purchases.reload()
    } catch (apiError) {
      setError(apiError.message)
    }
  }

  const orderPurchase = async (row) => {
    setError('')
    try {
      await purchaseApi.order(row.id)
      purchases.reload()
    } catch (apiError) {
      setError(apiError.message)
    }
  }

  const receivePurchase = async (row) => {
    setError('')
    try {
      const detail = await purchaseApi.get(row.id)
      const items = detail.items
        .filter((item) => Number(item.remainingQuantity) > 0)
        .map((item) => ({
          purchaseItemId: item.id,
          quantity: Number(item.remainingQuantity),
        }))
      if (items.length === 0) {
        setError('Nothing left to receive on this order.')
        return
      }
      await purchaseApi.receive(row.id, { items })
      purchases.reload()
    } catch (apiError) {
      setError(apiError.message)
    }
  }

  const columns = [
    { key: 'invoiceNumber', header: 'Order' },
    { key: 'supplierName', header: 'Supplier' },
    { key: 'warehouseName', header: 'Warehouse' },
    { key: 'totalAmount', header: 'Total', render: (row) => <Money value={row.totalAmount} /> },
    { key: 'status', header: 'Status', render: (row) => <StatusBadge status={row.status} /> },
    {
      key: 'actions',
      header: '',
      render: (row) => (
        <span className="page-actions">
          {row.status === 'DRAFT' ? (
            <button type="button" className="secondary" onClick={() => orderPurchase(row)}>
              Mark ordered
            </button>
          ) : null}
          {row.status === 'ORDERED' || row.status === 'PARTIALLY_RECEIVED' ? (
            <button type="button" className="secondary" onClick={() => receivePurchase(row)}>
              Receive
            </button>
          ) : null}
        </span>
      ),
    },
  ]

  return (
    <>
      <PageHeader title="Purchasing" description="Purchase orders and goods receipts." />
      <ErrorBanner message={error || purchases.error} />

      <form className="card" onSubmit={createPurchase}>
        <h2>New purchase order</h2>
        <div className="form-grid">
          <Field label="Supplier">
            <select
              value={form.supplierId}
              onChange={(event) => setForm({ ...form, supplierId: event.target.value })}
              required
            >
              <option value="">Select supplier</option>
              {(suppliers.data?.content ?? []).map((supplier) => (
                <option key={supplier.id} value={supplier.id}>
                  {supplier.name}
                </option>
              ))}
            </select>
          </Field>
          <Field label="Warehouse">
            <select
              value={form.warehouseId}
              onChange={(event) => setForm({ ...form, warehouseId: event.target.value })}
              required
            >
              <option value="">Select warehouse</option>
              {(warehouses.data?.content ?? []).map((warehouse) => (
                <option key={warehouse.id} value={warehouse.id}>
                  {warehouse.name}
                </option>
              ))}
            </select>
          </Field>
          <Field label="Product">
            <select
              value={form.productId}
              onChange={(event) => setForm({ ...form, productId: event.target.value })}
              required
            >
              <option value="">Select product</option>
              {(products.data?.content ?? []).map((product) => (
                <option key={product.id} value={product.id}>
                  {product.sku} - {product.name}
                </option>
              ))}
            </select>
          </Field>
          <Field label="Quantity">
            <input
              type="number"
              step="0.001"
              min="0.001"
              value={form.quantity}
              onChange={(event) => setForm({ ...form, quantity: event.target.value })}
              required
            />
          </Field>
          <Field label="Unit cost">
            <input
              type="number"
              step="0.01"
              min="0"
              value={form.unitCost}
              onChange={(event) => setForm({ ...form, unitCost: event.target.value })}
              required
            />
          </Field>
        </div>
        <div className="page-actions" style={{ marginTop: 12 }}>
          <button type="submit">Create order</button>
        </div>
      </form>

      <section className="card">
        <DataTable columns={columns} rows={purchases.data?.content} />
      </section>
    </>
  )
}
