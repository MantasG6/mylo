// Checks before a request is sent. Each returns the message to show under the field, or undefined.

export type Invalid = Record<string, string | undefined>

export const hasErrors = (invalid: Invalid) => Object.values(invalid).some(Boolean)

export function checkName(name: string, max: number) {
  if (!name.trim()) return 'Enter a name'
  if (name.trim().length > max) return `Use at most ${max} characters`
}

export function checkNumber(text: string) {
  const value = text.trim()
  if (!value) return 'Enter a number'
  if (/^-/.test(value)) return 'Enter 0 or more'
  if (!/^(\d+([.,]\d*)?|[.,]\d+)$/.test(value)) return 'Enter a number, like 2 or 2.5'
  if (/[.,]\d{4,}$/.test(value)) return 'Use at most 3 decimals'
}

/** Reads text that passed checkNumber; a comma works as the decimal separator. */
export const toNumber = (text: string) => Number(text.trim().replace(',', '.'))
