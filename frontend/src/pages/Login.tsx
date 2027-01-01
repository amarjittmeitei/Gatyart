import { useState } from 'react'
import { api, ApiError } from '../api'
import { sessionExpired, setSession } from '../session'
import { Field, Form, Result, useAction } from '../ui'

export default function Login() {
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const action = useAction()

  const signIn = () =>
    action.run(async () => {
      const { accessToken, username: name, role } = await api.login(username, password)
      if (role !== 'PLATFORM_ADMIN' && role !== 'TENANT_ADMIN') {
        throw new ApiError(403, 'This account is for services and cannot sign in here.')
      }
      setSession({ accessToken, username: name, role })
    })

  return (
    <div className="login">
      <div className="login-brand">
        <span className="wordmark">Gatyart</span>
        <p>One front door for your services.</p>
      </div>
      <main className="login-form">
        <h1>Sign in</h1>
        {sessionExpired() && !action.error && <div className="notice">Your session ended. Sign in again.</div>}
        <Form onSubmit={signIn}>
          <Field label="Username" autoComplete="username" autoFocus required value={username}
            onChange={(e) => setUsername(e.target.value)} />
          <Field label="Password" type="password" autoComplete="current-password" required value={password}
            onChange={(e) => setPassword(e.target.value)} />
          <Result action={action} />
          <button className="button" disabled={action.busy}>Sign in</button>
        </Form>
      </main>
    </div>
  )
}
