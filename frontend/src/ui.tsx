import {
  useCallback,
  useEffect,
  useId,
  useRef,
  useState,
  type FormEvent,
  type InputHTMLAttributes,
  type ReactNode,
} from 'react'
import { ApiError } from './api'

/** Loads data when the page opens and whenever deps change. */
export function useLoad<T>(load: () => Promise<T>, deps: unknown[]) {
  const [state, setState] = useState<{ data?: T; error?: string }>({})
  const [attempt, setAttempt] = useState(0)

  useEffect(() => {
    let stale = false
    load().then(
      (data) => !stale && setState({ data }),
      (error: Error) => !stale && setState({ error: error.message }),
    )
    return () => {
      stale = true
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [...deps, attempt])

  const reload = useCallback(() => setAttempt((n) => n + 1), [])
  const setData = useCallback((data: T) => setState({ data }), [])
  return { ...state, reload, setData }
}

/** Runs a save or delete, and keeps track of progress, errors and the success message. */
export function useAction() {
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState<ApiError | null>(null)
  const [done, setDone] = useState('')

  async function run(action: () => Promise<unknown>, message = '') {
    setBusy(true)
    setError(null)
    setDone('')
    try {
      await action()
      setDone(message)
    } catch (caught) {
      setError(caught instanceof ApiError ? caught : new ApiError(0, 'Something went wrong. Try again.'))
    } finally {
      setBusy(false)
    }
  }

  return { busy, error, done, run }
}

type Action = ReturnType<typeof useAction>

export function Form({ onSubmit, children, className }: { onSubmit: () => void; children: ReactNode; className?: string }) {
  return (
    <form
      className={className ?? 'form'}
      onSubmit={(event: FormEvent) => {
        event.preventDefault()
        onSubmit()
      }}
    >
      {children}
    </form>
  )
}

/** Shows the result of an action. known lists the fields that already show their own error. */
export function Result({ action, known = [] }: { action: Action; known?: string[] }) {
  if (action.error) {
    const other = Object.entries(action.error.fields).filter(([field]) => !known.includes(field))
    return (
      <div className="notice notice-error" role="alert">
        {Object.keys(action.error.fields).length > 0 && other.length === 0
          ? 'Some fields need fixing. They are marked in red above.'
          : action.error.message}
        {other.length > 0 && (
          <ul>
            {other.map(([field, message]) => (
              <li key={field}>
                {field} {message}
              </li>
            ))}
          </ul>
        )}
      </div>
    )
  }
  return (
    <span className="done" role="status">
      {action.done}
    </span>
  )
}

/** The server's messages start in lowercase, such as "must be at least 12 characters". */
export function sentence(message: string) {
  return message.charAt(0).toUpperCase() + message.slice(1)
}

export function Field({
  label,
  hint,
  error,
  ...input
}: { label: string; hint?: string; error?: string } & InputHTMLAttributes<HTMLInputElement>) {
  const id = useId()
  return (
    <div className="field">
      <label htmlFor={id}>{label}</label>
      <input id={id} aria-invalid={!!error} aria-describedby={`${id}-note`} {...input} />
      <p id={`${id}-note`} className={error ? 'field-error' : 'hint'}>
        {error ? sentence(error) : hint}
      </p>
    </div>
  )
}

export function Check({ label, hint, ...input }: { label: string; hint?: string } & InputHTMLAttributes<HTMLInputElement>) {
  return (
    <label className="check">
      <input type="checkbox" {...input} />
      <span>
        {label}
        {hint && <span className="hint">{hint}</span>}
      </span>
    </label>
  )
}

export function Dialog({ title, onClose, children }: { title: string; onClose: () => void; children: ReactNode }) {
  const ref = useRef<HTMLDialogElement>(null)
  const titleId = useId()
  useEffect(() => {
    const dialog = ref.current!
    if (!dialog.open) dialog.showModal()
  }, [])
  return (
    <dialog ref={ref} aria-labelledby={titleId} onClose={onClose}>
      <h2 id={titleId}>{title}</h2>
      {children}
    </dialog>
  )
}

export function Confirm({
  title,
  button,
  onConfirm,
  onClose,
  children,
}: {
  title: string
  button: string
  onConfirm: () => Promise<unknown>
  onClose: () => void
  children: ReactNode
}) {
  const action = useAction()
  return (
    <Dialog title={title} onClose={onClose}>
      <p>{children}</p>
      <Result action={action} />
      <div className="actions">
        <button type="button" className="button danger" disabled={action.busy} onClick={() => action.run(onConfirm)}>
          {button}
        </button>
        <button type="button" className="button quiet" onClick={onClose}>
          Cancel
        </button>
      </div>
    </Dialog>
  )
}

export function Pager({ page, onPage }: { page: { number: number; totalPages: number }; onPage: (n: number) => void }) {
  if (page.totalPages <= 1) return null
  return (
    <nav className="pager" aria-label="Pages">
      <button className="button quiet" disabled={page.number === 0} onClick={() => onPage(page.number - 1)}>
        Previous
      </button>
      <span>
        Page {page.number + 1} of {page.totalPages}
      </span>
      <button className="button quiet" disabled={page.number + 1 >= page.totalPages} onClick={() => onPage(page.number + 1)}>
        Next
      </button>
    </nav>
  )
}

export function LoadError({ message, onRetry }: { message: string; onRetry: () => void }) {
  return (
    <div className="notice notice-error" role="alert">
      <p>{message}</p>
      <button className="button quiet" onClick={onRetry}>
        Try again
      </button>
    </div>
  )
}

const dateFormat = new Intl.DateTimeFormat(undefined, { dateStyle: 'medium', timeStyle: 'short' })

export function formatDate(iso: string) {
  return dateFormat.format(new Date(iso))
}
