import { Navigate, NavLink, Outlet, Route, Routes, useLocation } from 'react-router'
import Login from './pages/Login'
import OrganizationDetail from './pages/OrganizationDetail'
import Organizations from './pages/Organizations'
import RouteEditor from './pages/RouteEditor'
import RouteHistory from './pages/RouteHistory'
import RouteList from './pages/RouteList'
import Settings from './pages/Settings'
import { setSession, useSession } from './session'

export default function App() {
  const session = useSession()
  if (!session) return <Login />

  // The server checks the role on every request too. This only decides which screens to show.
  const platform = session.role === 'PLATFORM_ADMIN'
  return (
    <Routes>
      <Route element={<Layout />}>
        {platform ? (
          <>
            <Route path="/organizations" element={<Organizations />} />
            <Route path="/organizations/:organizationId" element={<OrganizationDetail />} />
          </>
        ) : (
          <>
            <Route path="/routes" element={<RouteList />} />
            <Route path="/new-route" element={<RouteEditor />} />
            <Route path="/routes/:routeId" element={<RouteEditor />} />
            <Route path="/routes/:routeId/history" element={<RouteHistory />} />
            <Route path="/settings" element={<Settings />} />
          </>
        )}
        <Route path="*" element={<Navigate to={platform ? '/organizations' : '/routes'} replace />} />
      </Route>
    </Routes>
  )
}

function Layout() {
  const session = useSession()!
  const creatingRoute = useLocation().pathname === '/new-route'
  return (
    <>
      <header className="topbar">
        <div className="topbar-inner">
          <span className="wordmark">Gatyart</span>
          <nav aria-label="Main">
            {session.role === 'PLATFORM_ADMIN' ? (
              <NavLink to="/organizations">Organizations</NavLink>
            ) : (
              <>
                <NavLink to="/routes" className={({ isActive }) => (isActive || creatingRoute ? 'active' : '')}>Routes</NavLink>
                <NavLink to="/settings">Settings</NavLink>
              </>
            )}
          </nav>
          <span className="whoami">{session.username}</span>
          <button className="signout" onClick={() => setSession(null)}>
            Sign out
          </button>
        </div>
      </header>
      <main>
        <Outlet />
      </main>
    </>
  )
}
