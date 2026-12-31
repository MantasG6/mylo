import { useRef, useState } from 'react'
import { ApiError } from './api'

/** Runs requests and keeps the latest one's busy/error state (earlier ones can't overwrite it); Retry repeats it. */
export function useAction() {
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState<ApiError | null>(null)
  const last = useRef<() => Promise<void>>(async () => {})
  const latest = useRef(0)
  async function run(fn: () => Promise<void>) {
    last.current = fn
    const id = ++latest.current
    setBusy(true)
    setError(null)
    try {
      await fn()
    } catch (e) {
      if (id === latest.current) setError(e instanceof ApiError ? e : new ApiError(0))
    } finally {
      if (id === latest.current) setBusy(false)
    }
  }
  return { busy, error, run, retry: () => run(last.current) }
}
