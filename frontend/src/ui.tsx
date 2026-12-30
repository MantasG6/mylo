// The few shared UI pieces from the spec: Sheet, Menu, Field, Banner, and request/error handling.
import { useEffect, useRef, useState, type InputHTMLAttributes, type ReactNode, type SelectHTMLAttributes } from 'react'
import { ApiError } from './api'

/** Bottom sheet on mobile, centred dialog on desktop. Native <dialog> gives Esc and focus handling;
 * a click on the dialog itself (outside .sheet-body) is a backdrop click. Focuses the [data-autofocus] input if any
 * (showModal would otherwise focus the first input, and React's autoFocus runs before showModal). */
export function Sheet({ title, onClose, children }: { title: string; onClose: () => void; children: ReactNode }) {
  const ref = useRef<HTMLDialogElement>(null)
  useEffect(() => {
    ref.current?.showModal()
    ref.current?.querySelector<HTMLElement>('[data-autofocus]')?.focus()
  }, [])
  return (
    <dialog
      ref={ref}
      className="sheet"
      aria-label={title}
      onCancel={(e) => { e.preventDefault(); onClose() }}
      onClick={(e) => e.target === ref.current && onClose()}
    >
      <div className="sheet-body">
        <h2>{title}</h2>
        {children}
      </div>
    </dialog>
  )
}

/** Kebab button with a small popover list. Items are [label, action, danger?]. */
export function Menu({ label, items }: { label: string; items: [string, () => void, boolean?][] }) {
  const [open, setOpen] = useState(false)
  return (
    <div className="menu">
      <button className="icon" aria-label={label} aria-expanded={open} onClick={() => setOpen(!open)}>⋮</button>
      {open && (
        <>
          <div className="menu-backdrop" onClick={() => setOpen(false)} />
          <ul>
            {items.map(([text, action, danger]) => (
              <li key={text}>
                <button className={danger ? 'danger' : ''} onClick={() => { setOpen(false); action() }}>
                  {text}
                </button>
              </li>
            ))}
          </ul>
        </>
      )}
    </div>
  )
}

export function Banner({ onRetry }: { onRetry: () => void }) {
  return (
    <div className="banner" role="alert">
      Can't reach Mylo
      <button type="button" className="secondary" onClick={onRetry}>Retry</button>
    </div>
  )
}

export function Field({ label, error, ...input }: { label: string; error?: ApiError | null } & InputHTMLAttributes<HTMLInputElement>) {
  const messages = input.name ? error?.errors?.[input.name] : undefined
  return (
    <label className="field">
      <span>{label}</span>
      <input {...input} aria-invalid={!!messages} />
      {messages?.map((m) => <small key={m}>{m}</small>)}
    </label>
  )
}

export function SelectField({ label, error, options, ...select }: {
  label: string
  error?: ApiError | null
  options: [value: string, text: string][]
} & SelectHTMLAttributes<HTMLSelectElement>) {
  const messages = select.name ? error?.errors?.[select.name] : undefined
  return (
    <label className="field">
      <span>{label}</span>
      <select {...select} aria-invalid={!!messages}>
        {options.map(([value, text]) => <option key={value} value={value}>{text}</option>)}
      </select>
      {messages?.map((m) => <small key={m}>{m}</small>)}
    </label>
  )
}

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

/** Error shown above a form. Field errors (400 `errors` for one of `fields`) are shown by <Field> instead. */
export function FormError({ error, fields, onRetry }: { error: ApiError | null; fields: string[]; onRetry: () => void }) {
  if (!error) return null
  if (error.status === 0 || error.status >= 500) return <Banner onRetry={onRetry} />
  if (error.status === 409) return <p className="error">That Position is taken - refresh and try again</p>
  const other = Object.entries(error.errors ?? {}).filter(([field]) => !fields.includes(field)).flatMap(([, m]) => m)
  if (error.errors && Object.keys(error.errors).length > 0 && other.length === 0) return null
  return <p className="error">{other.length ? other.join(' ') : error.detail}</p>
}

/** Save / Cancel row. */
export function Actions({ busy, disabled, onCancel, label = 'Save' }: { busy: boolean; disabled?: boolean; onCancel: () => void; label?: string }) {
  return (
    <div className="actions">
      <button type="button" className="secondary" onClick={onCancel}>Cancel</button>
      <button type="submit" className="primary" disabled={busy || disabled}>{busy ? 'Saving...' : label}</button>
    </div>
  )
}
