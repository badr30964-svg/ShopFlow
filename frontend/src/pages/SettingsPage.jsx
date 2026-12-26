import { useState } from 'react'
import DataTable from '../components/DataTable'
import ErrorBanner from '../components/ErrorBanner'
import PageHeader from '../components/PageHeader'
import { useApiData } from '../hooks/useApiData'
import { settingsApi } from '../services/shopService'

export default function SettingsPage() {
  const [error, setError] = useState('')
  const [auditFilter, setAuditFilter] = useState('')
  const settings = useApiData(() => settingsApi.list(), [])
  const audit = useApiData(
    () => settingsApi.auditLogs({ action: auditFilter || undefined, size: 20 }),
    [auditFilter],
  )

  const updateSetting = async (setting, value) => {
    setError('')
    try {
      await settingsApi.update(setting.key, value)
      settings.reload()
      audit.reload()
    } catch (apiError) {
      setError(apiError.message)
    }
  }

  const columns = [
    { key: 'key', header: 'Setting' },
    { key: 'description', header: 'Description', render: (row) => row.description ?? '-' },
    {
      key: 'value',
      header: 'Value',
      render: (row) => (
        <input
          defaultValue={row.value}
          onBlur={(event) => {
            if (event.target.value !== row.value) {
              updateSetting(row, event.target.value)
            }
          }}
        />
      ),
    },
    { key: 'updatedBy', header: 'Updated by', render: (row) => row.updatedBy ?? '-' },
    {
      key: 'updatedAt',
      header: 'Updated at',
      render: (row) => new Date(row.updatedAt).toLocaleString(),
    },
  ]

  return (
    <>
      <PageHeader
        title="Settings"
        description="Shop configuration and the audit trail of changes."
      />
      <ErrorBanner message={error || settings.error || audit.error} />

      <section className="card">
        <DataTable columns={columns} rows={settings.data} />
      </section>

      <section className="card">
        <h2>Audit log</h2>
        <div className="form-row" style={{ marginBottom: 12 }}>
          <input
            className="filter-input"
            placeholder="Filter by action"
            value={auditFilter}
            onChange={(event) => setAuditFilter(event.target.value)}
          />
        </div>
        <DataTable
          columns={[
            { key: 'action', header: 'Action' },
            { key: 'entityType', header: 'Entity' },
            { key: 'entityId', header: 'Entity id', render: (row) => row.entityId ?? '-' },
            { key: 'userId', header: 'User', render: (row) => row.userId ?? '-' },
            { key: 'details', header: 'Details' },
            {
              key: 'createdAt',
              header: 'When',
              render: (row) => new Date(row.createdAt).toLocaleString(),
            },
          ]}
          rows={audit.data?.content}
          emptyMessage="No audit entries yet."
        />
      </section>
    </>
  )
}
