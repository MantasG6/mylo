// Types and fetch helper for the Mylo API (docs/openapi.yaml).

export type TargetUnit =
  | 'NONE' | 'EUR' | 'USD' | 'GBP' | 'TIMES' | 'PAGES' | 'STEPS'
  | 'MINUTES' | 'HOURS' | 'KILOMETERS' | 'KILOGRAMS' | 'LITERS'
export type TargetPeriod = 'NONE' | 'DAY' | 'WEEK' | 'MONTH' | 'YEAR' | 'LIFETIME'
export type Goal = { id: number; name: string; target: number; targetUnit: TargetUnit; targetPeriod: TargetPeriod }
export type Widget = { id: number; type: 'GOAL'; workspaceId: number; position: number; content: Goal | null }
export type Workspace = { id: number; name: string; widgets: Widget[] }
export type Progress = { amount: number; id: object | null } // id is null when nothing is logged

/** status 0 = network error. `errors` maps field names to messages (400 only). */
export class ApiError extends Error {
  constructor(public status: number, public detail?: string, public errors?: Record<string, string[]>) {
    super(detail ?? `HTTP ${status}`)
  }
}

export async function api<T>(method: string, path: string, body?: unknown): Promise<T> {
  let res: Response
  try {
    res = await fetch(`/api${path}`, {
      method,
      headers: body === undefined ? undefined : { 'Content-Type': 'application/json' },
      body: body === undefined ? undefined : JSON.stringify(body),
    })
  } catch {
    throw new ApiError(0)
  }
  if (!res.ok) {
    const problem = await res.json().catch(() => ({}))
    throw new ApiError(res.status, problem.detail, problem.errors)
  }
  return res.status === 204 ? (undefined as T) : res.json()
}

/** Today as YYYY-MM-DD in the browser's local time zone. */
export function today(): string {
  const d = new Date()
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}
