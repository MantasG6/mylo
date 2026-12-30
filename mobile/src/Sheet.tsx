// The one Modal of a screen. A screen swaps its content when one sheet leads to another, because iOS cannot
// show a second Modal while the first is still closing.
import { useRef, type ReactNode } from 'react'
import { KeyboardAvoidingView, Modal, ScrollView, StyleSheet, View } from 'react-native'
import { useSafeAreaInsets } from 'react-native-safe-area-context'
import { FirstFocus, type Focus } from './firstFocus'
import { colors, radius, shadow, useLayout } from './theme'
import { Heading } from './ui'

/** Bottom sheet on phones, centred dialog from 768 px. Mount it to open it, unmount it to close it. */
export function Sheet({ title, onClose, children }: { title: string; onClose: () => void; children: ReactNode }) {
  const { wide } = useLayout()
  const insets = useSafeAreaInsets()
  // Focus has to wait for onShow: before that, the web Modal has not yet remembered which button to return focus to.
  // Content that is swapped in later is focused at once.
  const shown = useRef(false)
  const waiting = useRef<Focus>(undefined)
  const offer = useRef((focus: Focus) => { if (shown.current) focus(); else waiting.current = focus }).current

  return (
    <Modal transparent statusBarTranslucent navigationBarTranslucent aria-label={title} onRequestClose={onClose}
      onShow={() => { shown.current = true; waiting.current?.() }}>
      <KeyboardAvoidingView behavior="padding" style={[styles.screen, wide && styles.screenWide]}>
        {/* A View, not a Pressable, so that the keyboard never focuses it */}
        <View style={[StyleSheet.absoluteFill, styles.backdrop]} testID="backdrop" aria-hidden
          onStartShouldSetResponder={() => true} onResponderRelease={onClose} />
        <View style={[styles.sheet, wide && styles.sheetWide]}>
          <ScrollView style={styles.scroll} keyboardShouldPersistTaps="handled"
            contentContainerStyle={[styles.body, wide ? styles.bodyWide : { paddingBottom: 24 + insets.bottom }]}>
            <Heading level={2}>{title}</Heading>
            <FirstFocus.Provider value={offer}>{children}</FirstFocus.Provider>
          </ScrollView>
        </View>
      </KeyboardAvoidingView>
    </Modal>
  )
}

const styles = StyleSheet.create({
  screen: { flex: 1, justifyContent: 'flex-end' },
  screenWide: { justifyContent: 'center', alignItems: 'center', padding: 16 },
  backdrop: { backgroundColor: colors.backdrop },
  sheet: {
    width: '100%',
    maxHeight: '90%',
    flexShrink: 1,
    backgroundColor: colors.surface,
    borderTopLeftRadius: radius.tile,
    borderTopRightRadius: radius.tile,
    boxShadow: shadow,
    overflow: 'hidden',
  },
  sheetWide: { maxWidth: 440, borderRadius: radius.tile },
  scroll: { flexGrow: 0 },
  body: { gap: 16, paddingHorizontal: 16, paddingVertical: 24 },
  bodyWide: { paddingHorizontal: 24 },
})
