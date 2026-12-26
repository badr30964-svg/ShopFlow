export default function ErrorBanner({ message }) {
  if (!message) {
    return null
  }
  return <p className="banner banner-error">{message}</p>
}
