import { useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router'
import { api, type Organization, type OrganizationAdmin, type OrganizationStatus } from '../api'
import { Check, Confirm, Dialog, Field, Form, LoadError, Result, useAction, useLoad } from '../ui'

export default function OrganizationDetail() {
  const { organizationId = '' } = useParams()
  const { data: org, error, reload, setData } = useLoad(() => api.organizations.get(organizationId), [organizationId])

  return (
    <>
      <Link className="back" to="/organizations">All organizations</Link>
      {error && <LoadError message={error} onRetry={reload} />}
      {org && (
        <>
          <h1>{org.name}</h1>
          <p className="subtitle">{org.slug}</p>
          <Details key={org.id} org={org} onSaved={setData} />
          <Admin organizationId={org.id} />
          <Remove org={org} />
        </>
      )}
    </>
  )
}

function Details({ org, onSaved }: { org: Organization; onSaved: (org: Organization) => void }) {
  const action = useAction()
  const [name, setName] = useState(org.name)
  const [status, setStatus] = useState<OrganizationStatus>(org.status)

  return (
    <section>
      <h2>Details</h2>
      <Form onSubmit={() => action.run(async () => onSaved(await api.organizations.update(org.id, name.trim(), status)), 'Changes saved')}>
        <Field label="Name" required maxLength={150} value={name} error={action.error?.fields.name}
          onChange={(e) => setName(e.target.value)} />
        <Check label="Active" hint="When this is off, the organization's admin can't sign in."
          checked={status === 'ACTIVE'} onChange={(e) => setStatus(e.target.checked ? 'ACTIVE' : 'SUSPENDED')} />
        <div className="actions">
          <button className="button" disabled={action.busy}>Save changes</button>
          <Result action={action} known={['name']} />
        </div>
      </Form>
    </section>
  )
}

function Admin({ organizationId }: { organizationId: number }) {
  const { data: admin, error, reload, setData } = useLoad(() => api.admin.get(organizationId), [organizationId])
  return (
    <section>
      <h2>Admin</h2>
      {error && <LoadError message={error} onRetry={reload} />}
      {admin === null && <CreateAdmin organizationId={organizationId} onCreated={setData} />}
      {admin && <EditAdmin key={admin.id} admin={admin} onChanged={setData} />}
    </section>
  )
}

function CreateAdmin({ organizationId, onCreated }: { organizationId: number; onCreated: (admin: OrganizationAdmin) => void }) {
  const action = useAction()
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')

  return (
    <>
      <p>This organization has no admin yet. The admin signs in to manage its routes.</p>
      <Form onSubmit={() => action.run(async () => onCreated(await api.admin.create(organizationId, username.trim(), password)))}>
        <Field label="Username" required autoComplete="off" value={username} error={action.error?.fields.username}
          hint="3 to 100 letters, digits or . _ @ -" onChange={(e) => setUsername(e.target.value)} />
        <Field label="Password" type="password" required minLength={12} autoComplete="new-password" value={password}
          error={action.error?.fields.password} hint="At least 12 characters."
          onChange={(e) => setPassword(e.target.value)} />
        <Result action={action} known={['username', 'password']} />
        <div className="actions"><button className="button" disabled={action.busy}>Create admin</button></div>
      </Form>
    </>
  )
}

function EditAdmin({ admin, onChanged }: { admin: OrganizationAdmin; onChanged: (admin: OrganizationAdmin | null) => void }) {
  const action = useAction()
  const [username, setUsername] = useState(admin.username)
  const [enabled, setEnabled] = useState(admin.enabled)
  const [open, setOpen] = useState<'password' | 'delete' | null>(null)

  return (
    <>
      <Form onSubmit={() => action.run(async () => onChanged(await api.admin.update(admin.organizationId, username.trim(), enabled)), 'Changes saved')}>
        <Field label="Username" required autoComplete="off" value={username} error={action.error?.fields.username}
          onChange={(e) => setUsername(e.target.value)} />
        <Check label="Can sign in" checked={enabled} onChange={(e) => setEnabled(e.target.checked)} />
        <div className="actions">
          <button className="button" disabled={action.busy}>Save changes</button>
          <button type="button" className="button quiet" onClick={() => setOpen('password')}>Reset password</button>
          <button type="button" className="button quiet danger-text" onClick={() => setOpen('delete')}>Delete admin</button>
          <Result action={action} known={['username']} />
        </div>
      </Form>
      {open === 'password' && <ResetPassword admin={admin} onClose={() => setOpen(null)} />}
      {open === 'delete' && (
        <Confirm title={`Delete ${admin.username}?`} button="Delete admin" onClose={() => setOpen(null)}
          onConfirm={async () => { await api.admin.delete(admin.organizationId); onChanged(null) }}>
          This can't be undone. You can create a new admin for the organization afterwards.
        </Confirm>
      )}
    </>
  )
}

function ResetPassword({ admin, onClose }: { admin: OrganizationAdmin; onClose: () => void }) {
  const action = useAction()
  const [password, setPassword] = useState('')
  if (action.done) {
    return (
      <Dialog title="Password reset" onClose={onClose}>
        <p>Give {admin.username} the new password. They can change it under Settings.</p>
        <div className="actions"><button className="button" onClick={onClose}>Close</button></div>
      </Dialog>
    )
  }
  return (
    <Dialog title={`Reset password for ${admin.username}`} onClose={onClose}>
      <Form onSubmit={() => action.run(() => api.admin.resetPassword(admin.organizationId, password), 'done')}>
        <Field label="New password" type="password" required minLength={12} autoComplete="new-password" value={password}
          error={action.error?.fields.password} hint="At least 12 characters." onChange={(e) => setPassword(e.target.value)} />
        <Result action={action} known={['password']} />
        <div className="actions">
          <button className="button" disabled={action.busy}>Reset password</button>
          <button type="button" className="button quiet" onClick={onClose}>Cancel</button>
        </div>
      </Form>
    </Dialog>
  )
}

function Remove({ org }: { org: Organization }) {
  const navigate = useNavigate()
  const [open, setOpen] = useState(false)
  return (
    <section>
      <h2>Delete organization</h2>
      <p>Its admin won't be able to sign in any more. The name and slug stay taken.</p>
      <button className="button quiet danger-text" onClick={() => setOpen(true)}>Delete organization</button>
      {open && (
        <Confirm title={`Delete ${org.name}?`} button="Delete organization" onClose={() => setOpen(false)}
          onConfirm={async () => { await api.organizations.delete(org.id); navigate('/organizations') }}>
          You can't bring it back from here. To block it for a while instead, turn off Active.
        </Confirm>
      )}
    </section>
  )
}
