import { useState } from 'react'
import DataTable from '../components/DataTable'
import ErrorBanner from '../components/ErrorBanner'
import Field from '../components/Field'
import Money from '../components/Money'
import PageHeader from '../components/PageHeader'
import StatusBadge from '../components/StatusBadge'
import { useAuth } from '../auth/useAuth'
import { useApiData } from '../hooks/useApiData'
import { returnApi, salesApi } from '../services/shopService'

export default function ReturnsPage() {
  const { isManager } = useAuth()
  const [saleId, setSaleId] = useState('')
  const [saleItems, setSaleItems] = useState([])
  const [saleItemId, setSaleItemId] = useState('')
  const [quantity, setQuantity] = useState('1')
  const [reason, setReason] = useState('')
  const [error, setError] = useState('')

  const returns = useApiData(() => returnApi.list({ size: 50 }), [])

  const loadSale = async () => {
    setError('')
    try {
      const sale = await salesApi.get(saleId)
      setSaleItems(sale.items)
      setSaleItemId(sale.items.length ? String(sale.items[0].id) : '')
    } catch (apiError) {
      setError(apiError.message)
    }
  }

  const createReturn = async (event) => {
    event.preventDefault()
    setError('')
    try {
      await returnApi.create(saleId, {
        reason,
        items: [{ saleItemId: Number(saleItemId), quantity: Number(quantity) }],
      })
      setReason('')
      setSaleItems([])
      setSaleId('')
      returns.reload()
    } catch (apiError) {
      setError(apiError.message)
    }
  }

  const act = async (row, action) => {
    setError('')
    try {
      if (action === 'approve') {
        await returnApi.approve(row.id, { inspectionResult: 'checked', restock: true })
      } else if (action === 'complete') {
        await returnApi.complete(row.id)
      } else {
        await returnApi.reject(row.id, 'Rejected by manager')
      }
      returns.reload()
    } catch (apiError) {
      setError(apiError.message)
    }
  }

  const columns = [
    { key: 'returnNumber', header: 'Return' },
    { key: 'invoiceNumber', header: 'Sale' },
    { key: 'refundAmount', header: 'Refund', render: (row) => <Money value={row.refundAmount} /> },
    { key: 'status', header: 'Status', render: (row) => <StatusBadge status={row.status} /> },
    { key: 'requestedBy', header: 'Requested by' },
    {
      key: 'actions',
      header: '',
      render: (row) =>
        isManager ? (
          <span className="page-actions">
            {row.status === 'REQUESTED' ? (
              <>
                <button type="button" className="secondary" onClick={() => act(row, 'approve')}>
                  Approve
                </button>
                <button type="button" className="secondary" onClick={() => act(row, 'reject')}>
                  Reject
                </button>
              </>
            ) : null}
            {row.status === 'APPROVED' ? (
              <button type="button" className="secondary" onClick={() => act(row, 'complete')}>
                Complete
              </button>
            ) : null}
          </span>
        ) : null,
    },
  ]

  return (
    <>
      <PageHeader title="Returns" description="Sales returns, approvals and refunds." />
      <ErrorBanner message={error || returns.error} />

      <form className="card" onSubmit={createReturn}>
        <h2>New return</h2>
        <div className="form-row">
          <Field label="Sale id">
            <input value={saleId} onChange={(event) => setSaleId(event.target.value)} />
          </Field>
          <button type="button" className="secondary" onClick={loadSale} disabled={!saleId}>
            Load sale
          </button>
          {saleItems.length ? (
            <Field label="Line">
              <select value={saleItemId} onChange={(event) => setSaleItemId(event.target.value)}>
                {saleItems.map((item) => (
                  <option key={item.id} value={item.id}>
                    {item.productName} (sold {Number(item.quantity).toFixed(3)})
                  </option>
                ))}
              </select>
            </Field>
          ) : null}
          <Field label="Quantity">
            <input
              type="number"
              step="0.001"
              min="0.001"
              value={quantity}
              onChange={(event) => setQuantity(event.target.value)}
            />
          </Field>
          <Field label="Reason">
            <input value={reason} onChange={(event) => setReason(event.target.value)} />
          </Field>
          <button type="submit" disabled={!saleItemId}>
            Request return
          </button>
        </div>
      </form>

      <section className="card">
        <DataTable columns={columns} rows={returns.data?.content} />
      </section>
    </>
  )
}
