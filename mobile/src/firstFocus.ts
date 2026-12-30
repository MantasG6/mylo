// Lets a sheet's content say which element gets the focus when the sheet opens.
import { createContext, useContext, useEffect, useRef } from 'react'

export type Focus = () => void
export const FirstFocus = createContext<((focus: Focus) => void) | null>(null)

/** Ref for the element a sheet focuses first. Outside a sheet it does nothing. */
export function useFirstFocus<T extends { focus: Focus }>(enabled = false) {
  const ref = useRef<T>(null)
  const offer = useContext(FirstFocus)
  useEffect(() => { if (enabled) offer?.(() => ref.current?.focus()) }, [])
  return ref
}
