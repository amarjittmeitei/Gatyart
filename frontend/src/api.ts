import { getSession, setSession } from './session'

export type Page<T> = {
  content: T[]
  page: { size: number; number: number; totalElements: number; totalPages: number }
}

export type OrganizationStatus = 'ACTIVE' | 'SUSPENDED'

export type Organization = {
  id: number
  name: string
  slug: string
  status: OrganizationStatus
  createdAt: string
  updatedAt: string
}

export type OrganizationAdmin = {
  id: number
  organizationId: number
  username: string
  enabled: boolean
  createdAt: string
}

export type HeaderRule = {
  direction: 'REQUEST' | 'RESPONSE'
  action: 'SET' | 'REMOVE'
  name: string
  value: string | null
}

export type RouteInput = {
  routeId: string
  name: string
  pathPattern: string
  targetBaseUrl: string
  targetPathPrefix: string
  allowedMethods: string[]
  requestsPerMinute: number | null
  responseTimeoutMs: number
  idempotencyEnabled: boolean
  active: boolean
  headerRules: HeaderRule[]
}

export type ApiRoute = RouteInput & { configurationVersion: number; createdAt: string; updatedAt: string }

export type RouteVersion = {
  version: number
  changeType: 'CREATED' | 'UPDATED' | 'DELETED'
  createdAt: string
  /** Versions saved before a setting existed do not contain it. */
  configuration: Partial<ApiRoute>
}

export class ApiError extends Error {
  constructor(
    readonly status: number,
    message: string,
    /** Messages by field name, when the server rejected specific fields. */
    readonly fields: Record<string, string> = {},
  ) {
    super(message)
  }
}

async function request<T>(method: string, path: string, body?: unknown): Promise<T> {
  const session = getSession()
  const headers: Record<string, string> = {}
  if (session) headers.Authorization = `Bearer ${session.accessToken}`
  if (body !== undefined) headers['Content-Type'] = 'application/json'

  let response: Response
  try {
    response = await fetch(`/api/v1${path}`, {
      method,
      headers,
      body: body === undefined ? undefined : JSON.stringify(body),
    })
  } catch {
    throw new ApiError(0, 'Could not reach the server. Check that it is running, then try again.')
  }

  const text = await response.text()
  let data = null
  try {
    data = text ? JSON.parse(text) : null
  } catch {
    // Not JSON, for example an error page from a proxy
  }

  if (!response.ok) {
    if (response.status === 401 && session) setSession(null, true)
    const message =
      data?.detail ??
      (response.status >= 500
        ? 'The server could not complete this. Check that the management service is running, then try again.'
        : `The request failed with status ${response.status}.`)
    throw new ApiError(response.status, message, data?.errors)
  }
  return data as T
}

const id = encodeURIComponent

export const api = {
  login: (username: string, password: string) =>
    request<{ accessToken: string; username: string; role: string }>('POST', '/auth/login', { username, password }),

  organizations: {
    list: (page: number) => request<Page<Organization>>('GET', `/organizations?page=${page}&size=20`),
    get: (orgId: string) => request<Organization>('GET', `/organizations/${id(orgId)}`),
    create: (name: string, slug: string) => request<Organization>('POST', '/organizations', { name, slug }),
    update: (orgId: number, name: string, status: OrganizationStatus) =>
      request<Organization>('PUT', `/organizations/${orgId}`, { name, status }),
    delete: (orgId: number) => request<void>('DELETE', `/organizations/${orgId}`),
  },

  admin: {
    /** Null when the organization has no admin. */
    get: (orgId: number) =>
      request<OrganizationAdmin>('GET', `/organizations/${orgId}/admin`).catch((error) => {
        if (error instanceof ApiError && error.status === 404) return null
        throw error
      }),
    create: (orgId: number, username: string, password: string) =>
      request<OrganizationAdmin>('POST', `/organizations/${orgId}/admin`, { username, password }),
    update: (orgId: number, username: string, enabled: boolean) =>
      request<OrganizationAdmin>('PUT', `/organizations/${orgId}/admin`, { username, enabled }),
    resetPassword: (orgId: number, password: string) =>
      request<void>('PUT', `/organizations/${orgId}/admin/password`, { password }),
    delete: (orgId: number) => request<void>('DELETE', `/organizations/${orgId}/admin`),
  },

  me: {
    organization: () => request<Organization>('GET', '/me/organization'),
    renameOrganization: (name: string) => request<Organization>('PUT', '/me/organization', { name }),
    changePassword: (oldPassword: string, newPassword: string) =>
      request<void>('PUT', '/me/password', { oldPassword, newPassword }),
  },

  routes: {
    list: (page: number) => request<Page<ApiRoute>>('GET', `/me/routes?page=${page}&size=20`),
    get: (routeId: string) => request<ApiRoute>('GET', `/me/routes/${id(routeId)}`),
    create: (route: RouteInput) => request<ApiRoute>('POST', '/me/routes', route),
    update: (route: RouteInput) => request<ApiRoute>('PUT', `/me/routes/${id(route.routeId)}`, route),
    delete: (routeId: string) => request<void>('DELETE', `/me/routes/${id(routeId)}`),
    versions: (routeId: string, page: number) =>
      request<Page<RouteVersion>>('GET', `/me/routes/${id(routeId)}/versions?page=${page}&size=20`),
  },
}
