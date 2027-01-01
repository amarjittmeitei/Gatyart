import { useSyncExternalStore } from 'react'

export type Session = {
  accessToken: string
  username: string
  role: 'PLATFORM_ADMIN' | 'TENANT_ADMIN'
}

const KEY = 'gatyart.session'
const listeners = new Set<() => void>()
let current = read()
let ended = false

// sessionStorage keeps you signed in when the page reloads, and forgets the token when the tab closes
function read(): Session | null {
  try {
    return JSON.parse(sessionStorage.getItem(KEY) ?? 'null')
  } catch {
    return null
  }
}

export function getSession() {
  return current
}

/** Pass null to sign out. expired shows a notice on the sign-in page. */
export function setSession(session: Session | null, expired = false) {
  current = session
  ended = expired
  try {
    if (session) sessionStorage.setItem(KEY, JSON.stringify(session))
    else sessionStorage.removeItem(KEY)
  } catch {
    // Storage is blocked: the session still works until the page reloads
  }
  listeners.forEach((listener) => listener())
}

export function sessionExpired() {
  return ended
}

export function useSession() {
  return useSyncExternalStore((listener) => {
    listeners.add(listener)
    return () => listeners.delete(listener)
  }, getSession)
}
