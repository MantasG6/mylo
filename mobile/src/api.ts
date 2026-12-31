// Types and fetch helper for the Mylo API (docs/openapi.yaml).
import Constants from 'expo-constants'
import { Platform } from 'react-native'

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

const base = apiAddress()

/** Where the API is. Expo writes EXPO_PUBLIC_* values into the bundle at build time. */
function apiAddress(): string {
  const configured = process.env.EXPO_PUBLIC_API_URL?.replace(/\/+$/, '')
  if (configured) return configured
  if (__DEV__) {
    // The machine that serves the app also runs the backend. On a phone, hostUri holds its address.
    const host = Platform.OS === 'web' ? location.hostname : Constants.expoConfig?.hostUri?.replace(/:\d+$/, '')
    return `http://${host || 'localhost'}:8080`
  }
  if (Platform.OS === 'web') return '' // served from the API's own address
  throw new Error('EXPO_PUBLIC_API_URL is not set. Builds for phones need the address of the Mylo API.')
}

export async function api<T>(method: string, path: string, body?: unknown): Promise<T> {
  let res: Response
  try {
    res = await fetch(`${base}/api${path}`, {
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
