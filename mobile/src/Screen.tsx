import type { ReactElement, ReactNode } from 'react'
import { KeyboardAvoidingView, Platform, ScrollView, StyleSheet, View } from 'react-native'
import { useSafeAreaInsets } from 'react-native-safe-area-context'
import { colors, radius, useLayout } from './theme'
import { Banner } from './ui'
import { useWorkspaces } from './workspaces'

/** The scrolling page of a route, with the banner of a failed Workspaces refresh on top. Its Retry also calls `onRetry`. */
export function Screen({ children, maxWidth = 1100, onRetry }: { children?: ReactNode; maxWidth?: number; onRetry?: () => void }) {
  const { pad } = useLayout()
  const insets = useSafeAreaInsets()
  const { failed, retry } = useWorkspaces()
  return (
    // Android only: iOS has automaticallyAdjustKeyboardInsets, and browsers do it themselves
    <KeyboardAvoidingView behavior="padding" enabled={Platform.OS === 'android'} style={styles.screen}>
      <ScrollView keyboardShouldPersistTaps="handled" automaticallyAdjustKeyboardInsets
        contentContainerStyle={{ padding: pad, paddingTop: pad + insets.top }}>
        <View style={[styles.content, { maxWidth }]}>
          {failed && <Banner onRetry={() => { retry(); onRetry?.() }} />}
          {children}
        </View>
      </ScrollView>
    </KeyboardAvoidingView>
  )
}

/** Tiles in one, two or three columns; a row's tiles are equally high. */
export function Grid({ children }: { children: ReactElement[] }) {
  const { columns, gap } = useLayout()
  return (
    <View style={[styles.grid, { margin: -gap / 2 }]}>
      {children.map((child) => (
        <View key={child.key} style={{ width: `${100 / columns}%`, padding: gap / 2 }}>{child}</View>
      ))}
    </View>
  )
}

export const LoadingTiles = () => <Grid>{[1, 2, 3].map((i) => <View key={i} style={styles.tile} />)}</Grid>
export const LoadingRows = () => [1, 2, 3].map((i) => <View key={i} style={styles.row} />)

const styles = StyleSheet.create({
  screen: { flex: 1 },
  content: { width: '100%', gap: 16 },
  grid: { flexDirection: 'row', flexWrap: 'wrap' },
  tile: { minHeight: 120, borderRadius: radius.tile, backgroundColor: colors.border },
  row: { height: 56, borderRadius: radius.control, backgroundColor: colors.border },
})
