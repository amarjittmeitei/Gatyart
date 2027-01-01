import { useState } from 'react'
import { api, type Organization } from '../api'
import { Field, Form, LoadError, Result, useAction, useLoad } from '../ui'

export default function Settings() {
  const { data: org, error, reload } = useLoad(api.me.organization, [])
  return (
    <>
      <h1>Settings</h1>
      <section>
        <h2>Organization</h2>
        {error && <LoadError message={error} onRetry={reload} />}
        {org && <Rename org={org} />}
      </section>
      <section>
        <h2>Password</h2>
        <ChangePassword />
      </section>
    </>
  )
}

function Rename({ org }: { org: Organization }) {
  const action = useAction()
  const [name, setName] = useState(org.name)
  return (
    <Form onSubmit={() => action.run(() => api.me.renameOrganization(name.trim()), 'Name saved')}>
      <Field label="Name" required maxLength={150} value={name} error={action.error?.fields.name}
        onChange={(e) => setName(e.target.value)} />
      <Field label="Slug" disabled value={org.slug} hint="Can't be changed." />
      <div className="actions">
        <button className="button" disabled={action.busy}>Save name</button>
        <Result action={action} known={['name']} />
      </div>
    </Form>
  )
}

function ChangePassword() {
  const action = useAction()
  const [old, setOld] = useState('')
  const [next, setNext] = useState('')
  const [repeat, setRepeat] = useState('')
  const mismatch = repeat !== '' && repeat !== next

  const save = () =>
    action.run(async () => {
      await api.me.changePassword(old, next)
      setOld('')
      setNext('')
      setRepeat('')
    }, 'Password changed')

  return (
    <Form onSubmit={save}>
      <Field label="Current password" type="password" required autoComplete="current-password" value={old}
        error={action.error?.fields.oldPassword} onChange={(e) => setOld(e.target.value)} />
      <Field label="New password" type="password" required minLength={12} autoComplete="new-password" value={next}
        error={action.error?.fields.newPassword} hint="At least 12 characters." onChange={(e) => setNext(e.target.value)} />
      <Field label="Repeat new password" type="password" required autoComplete="new-password" value={repeat}
        error={mismatch ? "The passwords don't match." : undefined} onChange={(e) => setRepeat(e.target.value)} />
      <div className="actions">
        <button className="button" disabled={action.busy || next !== repeat}>Change password</button>
        <Result action={action} known={['oldPassword', 'newPassword']} />
      </div>
    </Form>
  )
}
