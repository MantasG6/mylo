// Checks before a request is sent. Each returns the message to show under the field, or undefined.
import type { TargetUnit } from './api'
import { readAmount } from './units'

export type Invalid = Record<string, string | undefined>

export const hasErrors = (invalid: Invalid) => Object.values(invalid).some(Boolean)

export function checkName(name: string, max: number) {
  if (!name.trim()) return 'Enter a name'
  if (name.trim().length > max) return `Use at most ${max} characters`
}

/** `saved` is the stored amount: valid even with more decimals than the Unit allows. */
export function checkAmount(text: string, unit: TargetUnit, saved?: number) {
  const { value, problem } = readAmount(text, unit)
  return value === saved ? undefined : problem || undefined
}
