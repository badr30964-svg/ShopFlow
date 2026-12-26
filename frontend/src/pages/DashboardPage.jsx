import ErrorBanner from '../components/ErrorBanner'
import Money from '../components/Money'
import PageHeader from '../components/PageHeader'
import { useApiData } from '../hooks/useApiData'
import { reportApi } from '../services/shopService'

export default function DashboardPage() {
  const { data, error, loading } = useApiData(() => reportApi.dashboard(), [])

  return (
    <>
      <PageHeader
        title="Dashboard"
        description="Today's trading, stock position and customer balances."
      />
      <ErrorBanner message={error} />
      {loading ? <p className="muted">Loading dashboard...</p> : null}
      {data ? (
        <section className="cards">
          <article className="card stat">
            <span>Sales today</span>
            <strong>{data.todaySales.completedSales}</strong>
          </article>
          <article className="card stat">
            <span>Revenue today</span>
            <strong>
              <Money value={data.todaySales.netSales} />
            </strong>
          </article>
          <article className="card stat">
            <span>Stock value at cost</span>
            <strong>
              <Money value={data.inventory.stockValue} />
            </strong>
          </article>
          <article className="card stat">
            <span>Low stock products</span>
            <strong>{data.lowStockProducts}</strong>
          </article>
          <article className="card stat">
            <span>Customer outstanding</span>
            <strong>
              <Money value={data.customerOutstanding} />
            </strong>
          </article>
        </section>
      ) : null}
    </>
  )
}
