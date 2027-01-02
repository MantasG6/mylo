import type { ComponentProps } from 'react'
import type { TargetUnit } from './api'
import { Field } from './ui'
import { tidyAmount, UNITS } from './units'

/** Input for an amount in a Unit, which the label names. */
export function AmountField({ label, unit, value, onChangeText, ...field }: {
  unit: TargetUnit
  value: string
  onChangeText: (text: string) => void
} & Omit<ComponentProps<typeof Field>, 'value' | 'onChangeText' | 'inputMode' | 'autoComplete' | 'onBlur'>) {
  return (
    <Field {...field} label={UNITS[unit].label ? `${label} (${UNITS[unit].label})` : label}
      inputMode="decimal" autoComplete="off" value={value} onChangeText={onChangeText}
      onBlur={() => {
        const tidy = tidyAmount(value, unit)
        if (tidy !== value) onChangeText(tidy) // only a real change counts as typing
      }} />
  )
}
