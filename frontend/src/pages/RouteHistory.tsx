import { useState } from 'react'
import { Link, useParams } from 'react-router'
import { api, type HeaderRule, type RouteInput, type RouteVersion } from '../api'
import { formatDate, LoadError, Pager, useLoad } from '../ui'

const LABELS: Partial<Record<keyof RouteInput, string>> = {
  name: 'Name',
  pathPattern: 'Path',
  targetBaseUrl: 'Service address',
  targetPathPrefix: 'Path prefix',
  allowedMethods: 'Methods',
  requestsPerMinute: 'Requests per minute',
  responseTimeoutMs: 'Timeout (ms)',
  headerRules: 'Header rules',
  active: 'Active',
  idempotencyEnabled: 'Idempotency',
}
const SETTINGS = Object.keys(LABELS) as (keyof RouteInput)[]
const CHANGE = { CREATED: 'Created', UPDATED: 'Updated', DELETED: 'Deleted' }

export default function RouteHistory() {
  const { routeId = '' } = useParams()
  const [page, setPage] = useState(0)
  const { data, error, reload } = useLoad(() => api.routes.versions(routeId, page), [routeId, page])

  return (
    <>
      <Link className="back" to="/routes">All routes</Link>
      <h1>History of {routeId}</h1>
      {error && <LoadError message={error} onRetry={reload} />}
      {data?.content.length === 0 && <p className="empty">No saved versions. The next change to this route will be the first.</p>}
      <ol className="versions">
        {data?.content.map((version, i) => (
          <Version key={version.version} version={version} previous={data.content[i + 1]} />
        ))}
      </ol>
      {data && <Pager page={data.page} onPage={setPage} />}
    </>
  )
}

function Version({ version, previous }: { version: RouteVersion; previous?: RouteVersion }) {
  const now = version.configuration
  const before = previous?.configuration
  const changed = version.changeType === 'UPDATED' && before
    ? SETTINGS.filter((key) => show(now[key]) !== show(before[key]))
    : []

  return (
    <li>
      <div className="version-head">
        <h2>Version {version.version}</h2>
        <span>{CHANGE[version.changeType]}</span>
        <time dateTime={version.createdAt}>{formatDate(version.createdAt)}</time>
      </div>
      {changed.length > 0 && (
        <dl className="changes">
          {changed.map((key) => (
            <div key={key}>
              <dt>{LABELS[key]}</dt>
              <dd><del>{show(before![key])}</del> <ins>{show(now[key])}</ins></dd>
            </div>
          ))}
        </dl>
      )}
      <details>
        <summary>All settings</summary>
        <dl className="changes">
          {SETTINGS.map((key) => (
            <div key={key}><dt>{LABELS[key]}</dt><dd>{show(now[key])}</dd></div>
          ))}
        </dl>
      </details>
    </li>
  )
}

function show(value: RouteInput[keyof RouteInput] | undefined): string {
  if (value === null || value === undefined || value === '') return 'None'
  if (typeof value === 'boolean') return value ? 'On' : 'Off'
  if (Array.isArray(value)) return value.map(showItem).join(', ') || 'None'
  return String(value)
}

function showItem(item: string | HeaderRule) {
  if (typeof item === 'string') return item
  const side = item.direction === 'REQUEST' ? 'on request' : 'on response'
  return item.action === 'SET' ? `set ${item.name}: ${item.value} ${side}` : `remove ${item.name} ${side}`
}
