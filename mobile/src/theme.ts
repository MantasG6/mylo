// The design tokens of docs/ui-spec.md section 3.
import { useWindowDimensions } from 'react-native'

export const colors = {
  bg: '#F6F6F4',
  surface: '#FFFFFF',
  border: '#E3E3DE',
  dashed: '#C9C9C2', // dashed borders only, so they stand out from the background
  text: '#1D1D1B',
  muted: '#6B6B66',
  primary: '#3F4FD8',
  primaryHover: '#3240B8',
  primarySoft: '#ECEEFD',
  success: '#1F8A4C',
  danger: '#C0352B',
  dangerSoft: '#FBEDEC',
  backdrop: 'rgba(0, 0, 0, 0.3)',
}

/** Text sizes: hint 13, body 15, title 17/600, screen 22/700. */
export const fonts = {
  hint: { fontSize: 13, lineHeight: 18 },
  body: { fontSize: 15, lineHeight: 21 },
  title: { fontSize: 17, lineHeight: 24, fontWeight: '600' },
  screen: { fontSize: 22, lineHeight: 31, fontWeight: '700' },
} as const

export const radius = { control: 8, tile: 12, bar: 999 }
export const shadow = '0 8px 24px rgba(0, 0, 0, 0.12)'
export const touch = 44 // minimum touch target

/** The two breakpoints: a sidebar and dialogs from 768 px, a third tile column from 1200 px. */
export function useLayout() {
  const { width } = useWindowDimensions()
  const wide = width >= 768
  return { wide, columns: width >= 1200 ? 3 : wide ? 2 : 1, pad: wide ? 32 : 16, gap: wide ? 16 : 12 }
}
