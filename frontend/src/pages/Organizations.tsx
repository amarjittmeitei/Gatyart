import { useState } from 'react'
import { Link, useNavigate } from 'react-router'
import { api } from '../api'
import { Dialog, Field, Form, formatDate, LoadError, Pager, Result, useAction, useLoad } from '../ui'

export default function Organizations() {
  const [page, setPage] = useState(0)
  const [creating, setCreating] = useState(false)
  const { data, error, reload } = useLoad(() => api.organizations.list(page), [page])

  return (
    <>
      <div className="page-head">
        <h1>Organizations</h1>
        <button className="button" onClick={() => setCreating(true)}>New organization</button>
      </div>
      {error && <LoadError message={error} onRetry={reload} />}
      {data?.content.length === 0 && (
        <p className="empty">No organizations yet. Create one, then give it an admin who can set up its routes.</p>
      )}
      {data && data.content.length > 0 && (
        <table>
          <thead>
            <tr><th>Name</th><th>Slug</th><th>Status</th><th className="wide-only">Created</th></tr>
          </thead>
          <tbody>
            {data.content.map((org) => (
              <tr key={org.id}>
                <td><Link to={`/organizations/${org.id}`}>{org.name}</Link></td>
                <td>{org.slug}</td>
                <td><Status active={org.status === 'ACTIVE'} on="Active" off="Suspended" /></td>
                <td className="wide-only">{formatDate(org.createdAt)}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
      {data && <Pager page={data.page} onPage={setPage} />}
      {creating && <CreateOrganization onClose={() => setCreating(false)} />}
    </>
  )
}

export function Status({ active, on, off }: { active: boolean; on: string; off: string }) {
  return <span className={active ? 'status' : 'status status-off'}>{active ? on : off}</span>
}

function CreateOrganization({ onClose }: { onClose: () => void }) {
  const navigate = useNavigate()
  const action = useAction()
  const [name, setName] = useState('')
  const [slug, setSlug] = useState<string | null>(null)
  // Follows the name until you type your own
  const shownSlug = slug ?? name.toLowerCase().replace(/[^a-z0-9]+/g, '-').replace(/^-|-$/g, '')

  return (
    <Dialog title="New organization" onClose={onClose}>
      <Form onSubmit={() => action.run(async () => {
        const created = await api.organizations.create(name.trim(), shownSlug)
        navigate(`/organizations/${created.id}`)
      })}>
        <Field label="Name" required maxLength={150} value={name} error={action.error?.fields.name}
          onChange={(e) => setName(e.target.value)} />
        <Field label="Slug" required maxLength={100} value={shownSlug} error={action.error?.fields.slug}
          hint="Short name for web addresses. It can't be changed later."
          onChange={(e) => setSlug(e.target.value)} />
        <Result action={action} known={['name', 'slug']} />
        <div className="actions">
          <button className="button" disabled={action.busy}>Create organization</button>
          <button type="button" className="button quiet" onClick={onClose}>Cancel</button>
        </div>
      </Form>
    </Dialog>
  )
}
