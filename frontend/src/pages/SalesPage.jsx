import { useState } from 'react'
import DataTable from '../components/DataTable'
import ErrorBanner from '../components/ErrorBanner'
import Money from '../components/Money'
import PageHeader from '../components/PageHeader'
import StatusBadge from '../components/StatusBadge'
import { useApiData } from '../hooks/useApiData'
import { salesApi } from '../services/shopService'

export default function SalesPage() {
  const [status, setStatus] = useState('')
  const [selected, setSelected] = useState(null)
  const [error, setError] = useState('')

  const sales = useApiData(
    () => salesApi.list({ status: status || undefined, size: 50 }),
    [status],
  )

  const openSale = async (row) => {
    setError('')
    try {
      setSelected(await salesApi.get(row.id))
    } catch (apiError) {
      setError(apiError.message)
    }
  }

  const columns = [
    { key: 'invoiceNumber', header: 'Invoice' },
    { key: 'customerName', header: 'Customer', render: (row) => row.customerName ?? 'Walk-in' },
    { key: 'cashierName', header: 'Cashier' },
    { key: 'totalAmount', header: 'Total', render: (row) => <Money value={row.totalAmount} /> },
    { key: 'status', header: 'Status', render: (row) => <StatusBadge status={row.status} /> },
    {
      key: 'createdAt',
      header: 'Created',
      render: (row) => new Date(row.createdAt).toLocaleString(),
    },
    {
      key: 'actions',
      header: '',
      render: (row) => (
        <button type="button" className="secondary" onClick={() => openSale(row)}>
          View
        </button>
      ),
    },
  ]

  return (
    <>
      <PageHeader
        title="Sales"
        description="Completed, draft and cancelled sales."
        actions={
          <select value={status} onChange={(event) => setStatus(event.target.value)}>
            <option value="">All statuses</option>
            <option value="COMPLETED">Completed</option>
            <option value="DRAFT">Draft</option>
            <option value="CANCELLED">Cancelled</option>
          </select>
        }
      />
      <ErrorBanner message={error || sales.error} />

      <section className="card">
        <DataTable columns={columns} rows={sales.data?.content} />
      </section>

      {selected ? (
        <section className="card">
          <h2>
            {selected.invoiceNumber} <StatusBadge status={selected.status} />
          </h2>
          <DataTable
            columns={[
              { key: 'sku', header: 'SKU' },
              { key: 'productName', header: 'Product' },
              { key: 'quantity', header: 'Qty', render: (row) => Number(row.quantity).toFixed(3) },
              {
                key: 'unitPrice',
                header: 'Unit price',
                render: (row) => <Money value={row.unitPrice} />,
              },
              {
                key: 'subtotal',
                header: 'Line total',
                render: (row) => <Money value={row.subtotal} />,
              },
            ]}
            rows={selected.items}
          />
          <div className="totals" style={{ marginTop: 14 }}>
            <div>
              <span>Subtotal</span>
              <Money value={selected.subtotal} />
            </div>
            <div>
              <span>Discount</span>
              <Money value={selected.discountAmount} />
            </div>
            <div>
              <span>Tax</span>
              <Money value={selected.taxAmount} />
            </div>
            <div className="grand">
              <span>Total</span>
              <Money value={selected.totalAmount} />
            </div>
          </div>
        </section>
      ) : null}
    </>
  )
}
