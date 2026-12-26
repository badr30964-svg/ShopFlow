export default function Money({ value, currency = 'EGP' }) {
  const amount = Number(value ?? 0)
  return (
    <span>
      {amount.toLocaleString(undefined, {
        minimumFractionDigits: 2,
        maximumFractionDigits: 2,
      })}{' '}
      {currency}
    </span>
  )
}
