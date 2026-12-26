import { useState } from 'react'
import DataTable from '../components/DataTable'
import ErrorBanner from '../components/ErrorBanner'
import Field from '../components/Field'
import PageHeader from '../components/PageHeader'
import { useAuth } from '../auth/useAuth'
import { useApiData } from '../hooks/useApiData'
import { catalogApi, inventoryApi } from '../services/shopService'

export default function InventoryPage() {
  const { isManager } = useAuth()
  const [warehouseId, setWarehouseId] = useState('')
  const [movement, setMovement] = useState({
    productId: '',
    type: 'IN',
    quantity: '',
    reason: '',
  })
  const [error, setError] = useState('')

  const warehouses = useApiData(() => inventoryApi.warehouses({ size: 100 }), [])
  const products = useApiData(() => catalogApi.products({ size: 100 }), [])
  const activeWarehouseId =
    warehouseId || String(warehouses.data?.content?.[0]?.id ?? '')

  const balances = useApiData(
    () => inventoryApi.balances({ warehouseId: activeWarehouseId || undefined, size: 100 }),
    [activeWarehouseId],
  )
  const lowStock = useApiData(
    () => (activeWarehouseId ? inventoryApi.lowStock(activeWarehouseId) : Promise.resolve([])),
    [activeWarehouseId],
  )

  const submitMovement = async (event) => {
    event.preventDefault()
    setError('')
    try {
      await inventoryApi.recordMovement({
        productId: Number(movement.productId),
        warehouseId: Number(activeWarehouseId),
        type: movement.type,
        quantity: Number(movement.quantity),
        reason: movement.reason,
      })
      setMovement({ productId: '', type: 'IN', quantity: '', reason: '' })
      balances.reload()
      lowStock.reload()
    } catch (apiError) {
      setError(apiError.message)
    }
  }

  const balanceColumns = [
    { key: 'sku', header: 'SKU' },
    { key: 'productName', header: 'Product' },
    { key: 'warehouseName', header: 'Warehouse' },
    { key: 'quantity', header: 'Quantity', render: (row) => Number(row.quantity).toFixed(3) },
    {
      key: 'minStockLevel',
      header: 'Minimum',
      render: (row) => Number(row.minStockLevel).toFixed(2),
    },
    {
      key: 'lowStock',
      header: 'State',
      render: (row) => (
        <span className={`badge badge-${row.lowStock ? 'warning' : 'positive'}`}>
          {row.lowStock ? 'LOW' : 'OK'}
        </span>
      ),
    },
  ]

  return (
    <>
      <PageHeader
        title="Inventory"
        description="Stock by warehouse, movements and low-stock alerts."
        actions={
          <select
            value={activeWarehouseId}
            onChange={(event) => setWarehouseId(event.target.value)}
          >
            <option value="">All warehouses</option>
            {(warehouses.data?.content ?? []).map((warehouse) => (
              <option key={warehouse.id} value={warehouse.id}>
                {warehouse.name}
              </option>
            ))}
          </select>
        }
      />
      <ErrorBanner message={error || balances.error} />

      <section className="card">
        {balances.loading ? <p className="muted">Loading balances...</p> : null}
        <DataTable columns={balanceColumns} rows={balances.data?.content} />
      </section>

      {isManager ? (
        <section className="card">
          <h2>Record stock movement</h2>
          <form className="form-row" onSubmit={submitMovement}>
            <Field label="Product">
              <select
                value={movement.productId}
                onChange={(event) => setMovement({ ...movement, productId: event.target.value })}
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
            <Field label="Type">
              <select
                value={movement.type}
                onChange={(event) => setMovement({ ...movement, type: event.target.value })}
              >
                <option value="IN">Stock in</option>
                <option value="OUT">Stock out</option>
              </select>
            </Field>
            <Field label="Quantity">
              <input
                type="number"
                step="0.001"
                min="0.001"
                value={movement.quantity}
                onChange={(event) => setMovement({ ...movement, quantity: event.target.value })}
                required
              />
            </Field>
            <Field label="Reason">
              <input
                value={movement.reason}
                onChange={(event) => setMovement({ ...movement, reason: event.target.value })}
              />
            </Field>
            <button type="submit">Record</button>
          </form>
        </section>
      ) : null}

      <section className="card">
        <h2>Low stock</h2>
        {!activeWarehouseId ? (
          <p className="muted">Pick a warehouse to see low-stock products.</p>
        ) : (
          <DataTable
            columns={[
              { key: 'sku', header: 'SKU' },
              { key: 'productName', header: 'Product' },
              { key: 'quantity', header: 'On hand', render: (row) => Number(row.quantity).toFixed(3) },
              {
                key: 'minStockLevel',
                header: 'Minimum',
                render: (row) => Number(row.minStockLevel).toFixed(2),
              },
            ]}
            rows={lowStock.data}
            emptyMessage="No products are below their minimum."
          />
        )}
      </section>
    </>
  )
}
