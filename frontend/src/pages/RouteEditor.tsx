import { useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router'
import { api, type HeaderRule, type RouteInput } from '../api'
import { Check, Confirm, Field, Form, LoadError, Result, sentence, useAction, useLoad } from '../ui'

const METHODS = ['GET', 'HEAD', 'POST', 'PUT', 'PATCH', 'DELETE', 'OPTIONS']

const EMPTY: RouteInput = {
  routeId: '',
  name: '',
  pathPattern: '',
  targetBaseUrl: '',
  targetPathPrefix: '',
  allowedMethods: ['GET'],
  requestsPerMinute: null,
  responseTimeoutMs: 3000,
  idempotencyEnabled: false,
  active: true,
  headerRules: [],
}

export default function RouteEditor() {
  const { routeId } = useParams()
  const { data, error, reload } = useLoad(async () => (routeId ? api.routes.get(routeId) : EMPTY), [routeId])

  return (
    <>
      <Link className="back" to="/routes">All routes</Link>
      {error && <LoadError message={error} onRetry={reload} />}
      {data && <Editor key={routeId ?? 'new'} initial={data} isNew={!routeId} />}
    </>
  )
}

function Editor({ initial, isNew }: { initial: RouteInput; isNew: boolean }) {
  const navigate = useNavigate()
  const action = useAction()
  const [route, setRoute] = useState(initial)
  const [title, setTitle] = useState(initial.name)
  const [deleting, setDeleting] = useState(false)
  const errors = action.error?.fields ?? {}
  const set = (change: Partial<RouteInput>) => setRoute((current) => ({ ...current, ...change }))

  const save = () =>
    action.run(async () => {
      // Lists only what the API accepts, because a loaded route also has dates and a version
      const input: RouteInput = {
        routeId: route.routeId,
        name: route.name.trim(),
        pathPattern: route.pathPattern.trim(),
        targetBaseUrl: route.targetBaseUrl.trim(),
        targetPathPrefix: route.targetPathPrefix.trim(),
        allowedMethods: route.allowedMethods,
        requestsPerMinute: route.requestsPerMinute,
        responseTimeoutMs: route.responseTimeoutMs,
        idempotencyEnabled: route.idempotencyEnabled,
        active: route.active,
        headerRules: route.headerRules.map((rule) => ({ ...rule, value: rule.action === 'SET' ? rule.value : null })),
      }
      if (isNew) {
        await api.routes.create(input)
        navigate('/routes')
      } else {
        setTitle((await api.routes.update(input)).name)
      }
    }, 'Changes saved')

  return (
    <>
      <div className="page-head">
        <h1>{isNew ? 'New route' : title}</h1>
        {!isNew && <Link className="button quiet" to={`/routes/${route.routeId}/history`}>View history</Link>}
      </div>
      <Form onSubmit={save}>
        <div className="columns">
          <Field label="Name" required maxLength={200} value={route.name} error={errors.name}
            onChange={(e) => set({ name: e.target.value })} />
          <Field label="Route ID" required maxLength={100} disabled={!isNew} value={route.routeId} error={errors.routeId}
            hint={isNew ? "Lowercase letters, digits and hyphens. It can't be changed later." : "Can't be changed."}
            onChange={(e) => set({ routeId: e.target.value })} />
        </div>

        <h2>Where requests go</h2>
        <div className="columns">
          <Field label="Path" required maxLength={500} placeholder="/orders/**" value={route.pathPattern}
            error={errors.pathPattern} hint="Use * for one part, {name} for a named part, ** for everything after."
            onChange={(e) => set({ pathPattern: e.target.value })} />
          <Field label="Service address" required maxLength={1000} placeholder="http://localhost:9000"
            value={route.targetBaseUrl} error={errors.targetBaseUrl} hint="Only the host and port, with no path."
            onChange={(e) => set({ targetBaseUrl: e.target.value })} />
          <Field label="Path prefix at the service" maxLength={500} placeholder="/v1" value={route.targetPathPrefix}
            error={errors.targetPathPrefix} hint="Optional." onChange={(e) => set({ targetPathPrefix: e.target.value })} />
        </div>
        <fieldset>
          <legend>Allowed methods</legend>
          <div className="methods">
            {METHODS.map((method) => (
              <Check key={method} label={method} checked={route.allowedMethods.includes(method)}
                onChange={(e) => set({
                  allowedMethods: METHODS.filter((m) => (m === method ? e.target.checked : route.allowedMethods.includes(m))),
                })} />
            ))}
          </div>
          {route.allowedMethods.length === 0 && <p className="field-error">Choose at least one method.</p>}
        </fieldset>

        <h2>Limits</h2>
        <div className="columns">
          <Field label="Requests per minute" type="number" min={1} max={1000000} value={route.requestsPerMinute ?? ''}
            error={errors.requestsPerMinute} hint="Leave empty for no limit."
            onChange={(e) => set({ requestsPerMinute: e.target.value === '' ? null : Number(e.target.value) })} />
          <Field label="Timeout in milliseconds" type="number" required min={100} max={60000}
            value={route.responseTimeoutMs || ''} error={errors.responseTimeoutMs} hint="100 to 60,000."
            onChange={(e) => set({ responseTimeoutMs: Number(e.target.value) })} />
        </div>

        <h2>Header rules</h2>
        <HeaderRules rules={route.headerRules} errors={errors} onChange={(headerRules) => set({ headerRules })} />

        <h2>Behavior</h2>
        <Check label="Active" hint="When this is off, the route is saved but not used." checked={route.active}
          onChange={(e) => set({ active: e.target.checked })} />
        <Check label="Idempotency" hint="Lets callers safely repeat a request without it being processed twice."
          checked={route.idempotencyEnabled} onChange={(e) => set({ idempotencyEnabled: e.target.checked })} />

        {action.error && <Result action={action} known={[...Object.keys(EMPTY), ...ruleFields(route.headerRules)]} />}
        <div className="actions">
          <button className="button" disabled={action.busy || route.allowedMethods.length === 0}>
            {isNew ? 'Create route' : 'Save changes'}
          </button>
          {isNew
            ? <Link className="button quiet" to="/routes">Cancel</Link>
            : <button type="button" className="button quiet danger-text" onClick={() => setDeleting(true)}>Delete route</button>}
          {!action.error && <Result action={action} />}
        </div>
      </Form>
      {deleting && (
        <Confirm title={`Delete ${title}?`} button="Delete route" onClose={() => setDeleting(false)}
          onConfirm={async () => { await api.routes.delete(route.routeId); navigate('/routes') }}>
          Requests for this path will stop being forwarded. To pause it instead, turn off Active.
        </Confirm>
      )}
    </>
  )
}

function ruleFields(rules: HeaderRule[]) {
  return rules.flatMap((_, i) => [`headerRules[${i}].name`, `headerRules[${i}].value`])
}

function HeaderRules({ rules, errors, onChange }: {
  rules: HeaderRule[]
  errors: Record<string, string>
  onChange: (rules: HeaderRule[]) => void
}) {
  const edit = (index: number, change: Partial<HeaderRule>) =>
    onChange(rules.map((rule, i) => (i === index ? { ...rule, ...change } : rule)))

  return (
    <div className="rules">
      <p className="hint">Add or remove headers as requests and responses pass through. Don't put passwords or API keys here: values are stored as plain text.</p>
      {rules.map((rule, i) => {
        const error = errors[`headerRules[${i}].name`] ?? errors[`headerRules[${i}].value`]
        return (
          <div className="rule" key={i} role="group" aria-label={`Rule ${i + 1}`}>
            <select aria-label="Applies to" value={rule.direction}
              onChange={(e) => edit(i, { direction: e.target.value as HeaderRule['direction'] })}>
              <option value="REQUEST">On request</option>
              <option value="RESPONSE">On response</option>
            </select>
            <select aria-label="Action" value={rule.action}
              onChange={(e) => edit(i, { action: e.target.value as HeaderRule['action'] })}>
              <option value="SET">set</option>
              <option value="REMOVE">remove</option>
            </select>
            <input aria-label="Header name" placeholder="X-Tenant" required maxLength={200} value={rule.name}
              onChange={(e) => edit(i, { name: e.target.value })} />
            {rule.action === 'SET'
              ? <input aria-label="Header value" placeholder="Value" required maxLength={2000} value={rule.value ?? ''}
                  onChange={(e) => edit(i, { value: e.target.value })} />
              : <span />}
            <button type="button" className="button quiet" aria-label={`Delete rule ${i + 1}`}
              onClick={() => onChange(rules.filter((_, n) => n !== i))}>Delete</button>
            {error && <p className="field-error">{sentence(error)}</p>}
          </div>
        )
      })}
      {errors.headerRules && <p className="field-error">Header rules {errors.headerRules}.</p>}
      <button type="button" className="button quiet" disabled={rules.length >= 50}
        onClick={() => onChange([...rules, { direction: 'REQUEST', action: 'SET', name: '', value: '' }])}>
        Add header rule
      </button>
    </div>
  )
}
