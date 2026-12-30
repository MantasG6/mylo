// The Effective Date in a browser: its own date input.
import { useId } from 'react'
import type { DateFieldProps } from './DateField'
import { colors, radius, touch } from './theme'
import { FieldFrame } from './ui'

export function DateField({ label, value, max, onChange, messages }: DateFieldProps) {
  const messagesId = useId()
  const invalid = !!messages?.length
  return (
    <FieldFrame label={label} messages={messages} messagesId={messagesId}>
      <input type="date" aria-label={label} value={value} max={max} onChange={(e) => onChange(e.target.value)}
        aria-invalid={invalid} aria-describedby={invalid ? messagesId : undefined}
        style={{
          boxSizing: 'border-box',
          width: '100%',
          height: touch,
          padding: '0 12px',
          border: `1px solid ${invalid ? colors.danger : colors.border}`,
          borderRadius: radius.control,
          background: colors.surface,
          color: colors.text,
          font: '15px system-ui, -apple-system, "Segoe UI", Roboto, sans-serif',
        }} />
    </FieldFrame>
  )
}
