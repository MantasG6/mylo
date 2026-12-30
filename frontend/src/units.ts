// The Units a Goal can have, and how amounts are written and read. The API's list is TargetUnit.java.
import type { TargetUnit } from './api'

/** Per Unit: its name in the Goal form, what follows an amount, the same for exactly 1, and whether it is a currency. */
export const UNITS: Record<TargetUnit, { name: string; label: string; one?: string; currency?: true }> = {
  NONE: { name: 'Not set', label: '' },
  EUR: { name: 'Euro (€)', label: '€', currency: true },
  USD: { name: 'US dollar ($)', label: '$', currency: true },
  GBP: { name: 'British pound (£)', label: '£', currency: true },
  TIMES: { name: 'Times', label: 'times', one: 'time' },
  PAGES: { name: 'Pages', label: 'pages', one: 'page' },
  STEPS: { name: 'Steps', label: 'steps', one: 'step' },
  MINUTES: { name: 'Minutes (min)', label: 'min' },
  HOURS: { name: 'Hours (h)', label: 'h' },
  KILOMETERS: { name: 'Kilometers (km)', label: 'km' },
  KILOGRAMS: { name: 'Kilograms (kg)', label: 'kg' },
  LITERS: { name: 'Liters (L)', label: 'L' },
}

// The browser's language decides the separators. Nothing is rounded: the API stores at most 3 decimals.
const format = (amount: number, unit: TargetUnit, options: Intl.NumberFormatOptions = {}) =>
  new Intl.NumberFormat(undefined, {
    numberingSystem: 'latn', minimumFractionDigits: UNITS[unit].currency ? 2 : 0, maximumFractionDigits: 3, ...options,
  }).format(amount)

/** "1,234.50", without the Unit: for inputs. */
export const formatNumber = (amount: number, unit: TargetUnit) => format(amount, unit)

/** "€1,234.50", "20 pages" */
export function formatAmount(amount: number, unit: TargetUnit) {
  const { label, one, currency } = UNITS[unit]
  if (currency) return format(amount, unit, { style: 'currency', currency: unit, currencyDisplay: 'narrowSymbol' })
  return `${format(amount, unit)} ${amount === 1 && one ? one : label}`.trim()
}

const group = new Intl.NumberFormat(undefined, { numberingSystem: 'latn' }).formatToParts(1234567).find((p) => p.type === 'group')?.value
const GROUPED = group === '.' ? /^[1-9]\d{0,2}(\.\d{2,3})*\.\d{3}(,\d*)?$/ : /^[1-9]\d{0,2}(,\d{2,3})*,\d{3}(\.\d*)?$/
// Spaces and apostrophes group thousands in every language, because amounts get pasted.
const SPACED = /^[1-9]\d{0,2}([\s'’]\d{3})+(?!\d)/

/** Reads what the user typed, with a comma or a point as the decimal separator. `problem` is empty when it can be saved. */
export function readAmount(text: string, unit: TargetUnit): { value: number; problem: string } {
  let digits = text.trim().replace(SPACED, (n) => n.replace(/\D/g, ''))
  if ((group === ',' || group === '.') && GROUPED.test(digits)) digits = digits.replaceAll(group, '')
  digits = digits.replace(',', '.')
  const value = /^(\d+\.?\d*|\.\d+)$/.test(digits) ? Number(digits) : NaN
  const decimals = UNITS[unit].currency ? 2 : 3
  const problem = text === '' ? '' // `required` handles it
    : /^[-−]\s*\.?\d/.test(digits) ? 'Enter 0 or more'
    : Number.isNaN(value) ? `Enter a number, like ${formatNumber(1234.5, unit)}`
    : (digits.split('.')[1] ?? '').length > decimals ? `Use at most ${decimals} decimals`
    : ''
  return { value, problem }
}

/** The same number as formatNumber writes it; text that can't be saved stays as typed. */
export function tidyAmount(text: string, unit: TargetUnit) {
  const { value, problem } = readAmount(text, unit)
  return text === '' || problem ? text : formatNumber(value, unit)
}
