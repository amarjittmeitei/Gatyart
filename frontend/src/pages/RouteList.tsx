import { useState } from 'react'
import { Link } from 'react-router'
import { api, type ApiRoute } from '../api'
import { LoadError, Pager, useLoad } from '../ui'

export default function RouteList() {
  const [page, setPage] = useState(0)
  const { data, error, reload } = useLoad(() => api.routes.list(page), [page])

  return (
    <>
      <div className="page-head">
        <h1>Routes</h1>
        <Link className="button" to="/new-route">New route</Link>
      </div>
      {error && <LoadError message={error} onRetry={reload} />}
      {data?.content.length === 0 && (
        <p className="empty">No routes yet. A route sends requests for one path to one of your services.</p>
      )}
      <ul className="routes">
        {data?.content.map((route) => <RouteRow key={route.routeId} route={route} />)}
      </ul>
      {data && <Pager page={data.page} onPage={setPage} />}
    </>
  )
}

function RouteRow({ route }: { route: ApiRoute }) {
  const limit = route.requestsPerMinute
  return (
    <li className={route.active ? 'route' : 'route route-off'}>
      <div className="route-head">
        <Link to={`/routes/${route.routeId}`}>{route.name}</Link>
        {!route.active && <span className="status status-off">Off</span>}
        <span className="route-meta">{route.allowedMethods.join(', ')}</span>
        <span className="route-meta">{limit ? `${limit.toLocaleString()} per minute` : 'No limit'}</span>
      </div>
      <div className="route-line">
        <span>{route.pathPattern}</span>
        <span className="rail" role="img" aria-label="goes to" />
        <span>{route.targetBaseUrl + route.targetPathPrefix}</span>
      </div>
    </li>
  )
}
