import { useEffect, useState } from 'react'
import { NavLink, Outlet, useNavigate } from 'react-router-dom'
import { useAuth } from '../auth/useAuth'
import { loadQueue, syncQueue } from '../services/offlineQueue'

const NAV_ITEMS = [
  { to: '/', label: 'Dashboard', end: true, managerOnly: true },
  { to: '/pos', label: 'Point of sale' },
  { to: '/sales', label: 'Sales' },
  { to: '/products', label: 'Products' },
  { to: '/inventory', label: 'Inventory' },
  { to: '/customers', label: 'Customers' },
  { to: '/suppliers', label: 'Suppliers', managerOnly: true },
  { to: '/purchases', label: 'Purchasing', managerOnly: true },
  { to: '/returns', label: 'Returns' },
  { to: '/reports', label: 'Reports', managerOnly: true },
  { to: '/settings', label: 'Settings', managerOnly: true },
  { to: '/users', label: 'Users', managerOnly: true },
]

export default function AppLayout() {
  const { user, isManager, signOut } = useAuth()
  const navigate = useNavigate()
  const [online, setOnline] = useState(navigator.onLine)
  const [pending, setPending] = useState(loadQueue().length)
  const [syncMessage, setSyncMessage] = useState('')

  useEffect(() => {
    const goOnline = () => setOnline(true)
    const goOffline = () => setOnline(false)
    window.addEventListener('online', goOnline)
    window.addEventListener('offline', goOffline)
    return () => {
      window.removeEventListener('online', goOnline)
      window.removeEventListener('offline', goOffline)
    }
  }, [])

  useEffect(() => {
    if (!online) {
      return undefined
    }
    let active = true
    const run = async () => {
      const queued = loadQueue()
      if (active) {
        setPending(queued.length)
      }
      if (queued.length === 0) {
        return
      }
      try {
        const result = await syncQueue()
        if (!active) {
          return
        }
        setPending(loadQueue().length)
        setSyncMessage(
          `Synced ${result.synced}, duplicates ${result.duplicate}, conflicts ${result.conflicts.length}`,
        )
      } catch (error) {
        if (active) {
          setSyncMessage(error.message)
        }
      }
    }
    run()
    return () => {
      active = false
    }
  }, [online])

  const handleSignOut = async () => {
    await signOut()
    navigate('/login', { replace: true })
  }

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="brand">
          <strong>ShopFlow</strong>
          <span className="muted">Inventory &amp; sales</span>
        </div>
        <nav>
          {NAV_ITEMS.filter((item) => !item.managerOnly || isManager).map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              end={item.end}
              className={({ isActive }) => (isActive ? 'nav-link active' : 'nav-link')}
            >
              {item.label}
            </NavLink>
          ))}
        </nav>
      </aside>

      <div className="main">
        <header className="topbar">
          <div className="topbar-status">
            <span className={online ? 'dot dot-online' : 'dot dot-offline'} />
            {online ? 'Online' : 'Offline'}
            {pending > 0 ? <span className="pending"> {pending} pending</span> : null}
            {syncMessage ? <span className="muted"> {syncMessage}</span> : null}
          </div>
          <div className="topbar-user">
            <span>{user?.fullName}</span>
            <span className="badge badge-neutral">{user?.role}</span>
            <button type="button" className="link-button" onClick={handleSignOut}>
              Sign out
            </button>
          </div>
        </header>
        <main className="content">
          <Outlet />
        </main>
      </div>
    </div>
  )
}
