import { useState } from 'react'
import DataTable from '../components/DataTable'
import ErrorBanner from '../components/ErrorBanner'
import Money from '../components/Money'
import PageHeader from '../components/PageHeader'
import { useApiData } from '../hooks/useApiData'
import { reportApi } from '../services/shopService'

function toInstant(value) {
  return value ? new Date(value).toISOString() : undefined
}

export default function ReportsPage() {
  const [range, setRange] = useState({ from: '', to: '' })

  const query = { from: toInstant(range.from), to: toInstant(range.to) }
  const summary = useApiData(() => reportApi.salesSummary(query), [range])
  const byDay = useApiData(() => reportApi.salesByDay(query), [range])
  const profit = useApiData(() => reportApi.grossProfit(query), [range])
  const purchases = useApiData(() => reportApi.purchasesSummary(query), [range])
  const returns = useApiData(() => reportApi.returnsSummary(query), [range])

  return (
    <>
      <PageHeader
        title="Reports"
        description="Sales, profit, purchasing and returns for any period."
        actions={
          <span className="form-row">
            <input
              type="date"
              value={range.from}
              onChange={(event) => setRange({ ...range, from: event.target.value })}
            />
            <input
              type="date"
              value={range.to}
              onChange={(event) => setRange({ ...range, to: event.target.value })}
            />
          </span>
        }
      />
      <ErrorBanner message={summary.error || byDay.error || profit.error} />

      <section className="cards">
        <article className="card stat">
          <span>Completed sales</span>
          <strong>{summary.data?.completedSales ?? 0}</strong>
        </article>
        <article className="card stat">
          <span>Net sales</span>
          <strong>
            <Money value={summary.data?.netSales} />
          </strong>
        </article>
        <article className="card stat">
          <span>Discounts</span>
          <strong>
            <Money value={summary.data?.discounts} />
          </strong>
        </article>
        <article className="card stat">
          <span>Tax collected</span>
          <strong>
            <Money value={summary.data?.tax} />
          </strong>
        </article>
        <article className="card stat">
          <span>Gross profit</span>
          <strong>
            <Money value={profit.data?.grossProfit} />
          </strong>
        </article>
        <article className="card stat">
          <span>Purchasing spend</span>
          <strong>
            <Money value={purchases.data?.totalSpend} />
          </strong>
        </article>
        <article className="card stat">
          <span>Refunded</span>
          <strong>
            <Money value={returns.data?.refundedAmount} />
          </strong>
        </article>
      </section>

      <section className="card">
        <h2>Sales by day</h2>
        <DataTable
          columns={[
            { key: 'date', header: 'Date' },
            { key: 'salesCount', header: 'Sales' },
            { key: 'total', header: 'Total', render: (row) => <Money value={row.total} /> },
          ]}
          rows={byDay.data}
          emptyMessage="No sales in this period."
        />
      </section>
    </>
  )
}
