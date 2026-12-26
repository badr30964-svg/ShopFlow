const TONES = {
  COMPLETED: 'positive',
  RECEIVED: 'positive',
  APPROVED: 'positive',
  SYNCED: 'positive',
  DRAFT: 'neutral',
  REQUESTED: 'neutral',
  ORDERED: 'neutral',
  PARTIALLY_RECEIVED: 'warning',
  CONFLICT: 'warning',
  CANCELLED: 'negative',
  REJECTED: 'negative',
}

export default function StatusBadge({ status }) {
  const tone = TONES[status] ?? 'neutral'
  return <span className={`badge badge-${tone}`}>{status}</span>
}
