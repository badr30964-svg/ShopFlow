import { useMemo, useState } from 'react'
import DataTable from '../components/DataTable'
import ErrorBanner from '../components/ErrorBanner'
import Field from '../components/Field'
import Money from '../components/Money'
import PageHeader from '../components/PageHeader'
import { useApiData } from '../hooks/useApiData'
import { enqueue } from '../services/offlineQueue'
import { catalogApi, customerApi, inventoryApi, salesApi } from '../services/shopService'

const PAYMENT_METHODS = ['CASH', 'CARD', 'WALLET', 'BANK_TRANSFER']

function money(value) {
  return Number(value ?? 0).toFixed(2)
}

export default function PosPage() {
  const [search, setSearch] = useState('')
  const [cart, setCart] = useState([])
  const [warehouseId, setWarehouseId] = useState('')
  const [customerId, setCustomerId] = useState('')
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  const [sale, setSale] = useState(null)
  const [receipt, setReceipt] = useState(null)
  const [payment, setPayment] = useState({ amount: '', paymentMethod: 'CASH' })
  const [notice, setNotice] = useState('')

  const products = useApiData(
    () => catalogApi.products({ search, active: true, size: 50 }),
    [search],
  )
  const warehouses = useApiData(() => inventoryApi.warehouses({ size: 50 }), [])
  const customers = useApiData(() => customerApi.list({ size: 100 }), [])

  const activeWarehouseId =
    warehouseId || String(warehouses.data?.content?.[0]?.id ?? '')

  const total = useMemo(
    () =>
      cart.reduce(
        (sum, line) => sum + Number(line.sellingPrice) * Number(line.quantity),
        0,
      ),
    [cart],
  )

  const addToCart = (product) => {
    setNotice('')
    setCart((current) => {
      const existing = current.find((line) => line.id === product.id)
      if (existing) {
        return current.map((line) =>
          line.id === product.id
            ? { ...line, quantity: Number(line.quantity) + 1 }
            : line,
        )
      }
      return [...current, { ...product, quantity: 1 }]
    })
  }

  const changeQuantity = (productId, quantity) => {
    const value = Number(quantity)
    setCart((current) =>
      current.map((line) =>
        line.id === productId ? { ...line, quantity: value } : line,
      ),
    )
  }

  const removeLine = (productId) => {
    setCart((current) => current.filter((line) => line.id !== productId))
  }

  const resetSale = () => {
    setCart([])
    setSale(null)
    setReceipt(null)
    setPayment({ amount: '', paymentMethod: 'CASH' })
  }

  const checkout = async () => {
    if (cart.length === 0 || !activeWarehouseId) {
      setError('Add at least one product and choose a warehouse.')
      return
    }
    setError('')
    setBusy(true)
    const payload = {
      warehouseId: Number(activeWarehouseId),
      customerId: customerId ? Number(customerId) : null,
      items: cart.map((line) => ({
        productId: line.id,
        quantity: Number(line.quantity),
      })),
    }
    try {
      const created = await salesApi.create(payload)
      const confirmed = await salesApi.confirm(created.id)
      setSale(confirmed)
      setPayment({ amount: String(confirmed.totalAmount), paymentMethod: 'CASH' })
    } catch (apiError) {
      if (apiError.status === 0) {
        enqueue({
          clientTransactionId: crypto.randomUUID(),
          warehouseId: payload.warehouseId,
          customerId: payload.customerId,
          items: payload.items,
        })
        setNotice('Connection lost. The sale is saved on this device and will sync automatically.')
        resetSale()
      } else {
        setError(apiError.message)
      }
    } finally {
      setBusy(false)
    }
  }

  const takePayment = async (event) => {
    event.preventDefault()
    setError('')
    setBusy(true)
    try {
      await salesApi.addPayment(sale.id, {
        amount: Number(payment.amount),
        paymentMethod: payment.paymentMethod,
      })
      const data = await salesApi.receipt(sale.id)
      setReceipt(data)
      products.reload()
    } catch (apiError) {
      setError(apiError.message)
    } finally {
      setBusy(false)
    }
  }

  const productColumns = [
    { key: 'sku', header: 'SKU' },
    { key: 'name', header: 'Product' },
    { key: 'sellingPrice', header: 'Price', render: (row) => <Money value={row.sellingPrice} /> },
    {
      key: 'add',
      header: '',
      render: (row) => (
        <button type="button" className="secondary" onClick={() => addToCart(row)}>
          Add
        </button>
      ),
    },
  ]

  return (
    <>
      <PageHeader
        title="Point of sale"
        description="Build a sale, charge the customer and print the receipt."
        actions={
          <select
            value={activeWarehouseId}
            onChange={(event) => setWarehouseId(event.target.value)}
          >
            <option value="">Select warehouse</option>
            {(warehouses.data?.content ?? []).map((warehouse) => (
              <option key={warehouse.id} value={warehouse.id}>
                {warehouse.name}
              </option>
            ))}
          </select>
        }
      />
      <ErrorBanner message={error} />
      {notice ? <p className="banner banner-error">{notice}</p> : null}

      <div className="pos-grid">
        <section className="card">
          <input
            placeholder="Search products"
            value={search}
            onChange={(event) => setSearch(event.target.value)}
          />
          <div style={{ marginTop: 12 }}>
            {products.loading ? <p className="muted">Loading products...</p> : null}
            <DataTable columns={productColumns} rows={products.data?.content} />
          </div>
        </section>

        <section className="card">
          <h2>Cart</h2>
          {cart.length === 0 ? <p className="muted">The cart is empty.</p> : null}
          {cart.map((line) => (
            <div className="cart-line" key={line.id}>
              <div>
                <strong>{line.name}</strong>
                <div className="muted">
                  {line.sku} - <Money value={line.sellingPrice} />
                </div>
              </div>
              <input
                type="number"
                min="0.001"
                step="0.001"
                value={line.quantity}
                onChange={(event) => changeQuantity(line.id, event.target.value)}
              />
              <button type="button" className="secondary" onClick={() => removeLine(line.id)}>
                Remove
              </button>
            </div>
          ))}

          <div style={{ marginTop: 12 }}>
            <Field label="Customer">
              <select value={customerId} onChange={(event) => setCustomerId(event.target.value)}>
                <option value="">Walk-in customer</option>
                {(customers.data?.content ?? []).map((customer) => (
                  <option key={customer.id} value={customer.id}>
                    {customer.fullName}
                  </option>
                ))}
              </select>
            </Field>
          </div>

          <div className="totals" style={{ marginTop: 14 }}>
            <div className="grand">
              <span>Total</span>
              <Money value={total} />
            </div>
          </div>

          <div className="page-actions" style={{ marginTop: 14 }}>
            <button type="button" onClick={checkout} disabled={busy || cart.length === 0}>
              {busy ? 'Working...' : 'Charge'}
            </button>
            <button type="button" className="secondary" onClick={resetSale}>
              Clear
            </button>
          </div>

          {sale && !receipt ? (
            <form onSubmit={takePayment} style={{ marginTop: 18 }}>
              <h3>Payment for {sale.invoiceNumber}</h3>
              <div className="form-row">
                <Field label="Amount">
                  <input
                    type="number"
                    step="0.01"
                    min="0.01"
                    value={payment.amount}
                    onChange={(event) =>
                      setPayment({ ...payment, amount: event.target.value })
                    }
                    required
                  />
                </Field>
                <Field label="Method">
                  <select
                    value={payment.paymentMethod}
                    onChange={(event) =>
                      setPayment({ ...payment, paymentMethod: event.target.value })
                    }
                  >
                    {PAYMENT_METHODS.map((method) => (
                      <option key={method} value={method}>
                        {method}
                      </option>
                    ))}
                  </select>
                </Field>
                <button type="submit" disabled={busy}>
                  Take payment
                </button>
              </div>
            </form>
          ) : null}

          {receipt ? (
            <div style={{ marginTop: 18 }}>
              <h3>Receipt</h3>
              <div className="receipt">
                {`${receipt.storeName}\n${receipt.invoiceNumber}\nCashier: ${receipt.cashierName}\n`}
                {receipt.lines
                  .map(
                    (line) =>
                      `${money(line.quantity)} x ${line.productName} = ${money(line.subtotal)}`,
                  )
                  .join('\n')}
                {`\nSubtotal: ${money(receipt.subtotal)}\nDiscount: ${money(receipt.discountAmount)}\nTax: ${money(receipt.taxAmount)}\nTotal: ${money(receipt.totalAmount)}`}
              </div>
              <button type="button" className="secondary" onClick={resetSale}>
                New sale
              </button>
            </div>
          ) : null}
        </section>
      </div>
    </>
  )
}
