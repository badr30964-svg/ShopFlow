export default function ActiveBadge({ active }) {
  return (
    <span className={`badge badge-${active ? 'positive' : 'negative'}`}>
      {active ? 'Active' : 'Inactive'}
    </span>
  )
}
