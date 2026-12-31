// Days as YYYY-MM-DD in the device's local time zone. Never toISOString(), which gives the UTC day.
import { useEffect, useState } from 'react'
import { AppState } from 'react-native'

export function toDay(d: Date): string {
  return [String(d.getFullYear()).padStart(4, '0'), String(d.getMonth() + 1).padStart(2, '0'), String(d.getDate()).padStart(2, '0')].join('-')
}

export function fromDay(day: string): Date {
  const [year, month, date] = day.split('-').map(Number)
  return new Date(year, month - 1, date)
}

export const today = () => toDay(new Date())

/** Today, re-checked every minute and when the app comes to the front, so tiles roll over at midnight. */
export function useToday() {
  const [day, setDay] = useState(today)
  useEffect(() => {
    const check = () => setDay(today())
    const timer = setInterval(check, 60_000)
    const subscription = AppState.addEventListener('change', (state) => { if (state === 'active') check() })
    return () => { clearInterval(timer); subscription.remove() }
  }, [])
  return day
}
