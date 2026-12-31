// A choice from a fixed list. Its options take the place of the sheet's content, like the app's menus.
import { useContext, useId, useRef, type ComponentRef } from 'react'
import { Keyboard, Platform, Pressable, StyleSheet, View } from 'react-native'
import { SheetPage } from './Sheet'
import { Actions, Button, FieldFrame, fieldStyles, Row, T } from './ui'

/** Works only inside a <Sheet>. */
export function SelectField<Value extends string>({ label, value, options, onChange, disabled, messages }: {
  label: string
  value: Value
  options: Record<Value, { name: string }>
  onChange: (value: Value) => void
  disabled?: boolean
  messages?: string[]
}) {
  const showPage = useContext(SheetPage)
  const button = useRef<ComponentRef<typeof View>>(null)
  const messagesId = useId()
  const invalid = !!messages?.length

  function open() {
    Keyboard.dismiss()
    const close = () => showPage(null)
    showPage({
      title: label,
      onClosed: () => button.current?.focus(),
      content: (
        <>
          <View role="list" style={styles.list}>
            {(Object.keys(options) as Value[]).map((option) => (
              <View role="listitem" key={option}>
                <Row first={option === value} active={option === value} onPress={() => { onChange(option); close() }}>
                  <T style={styles.name}>{options[option].name}</T>
                  {option === value && <T aria-hidden>✓</T>}
                </Row>
              </View>
            ))}
          </View>
          <Actions><Button label="Cancel" onPress={close} /></Actions>
        </>
      ),
    })
  }

  return (
    <FieldFrame label={label} messages={messages} messagesId={messagesId}>
      <Pressable ref={button} role="button" disabled={disabled} onPress={open} aria-label={`${label}, ${options[value].name}`}
        {...(Platform.OS === 'web' && { 'aria-haspopup': 'dialog', 'aria-describedby': invalid ? messagesId : undefined })}
        style={[fieldStyles.input, styles.select, invalid && fieldStyles.invalid, disabled && styles.disabled]}>
        <T style={styles.name}>{options[value].name}</T>
        <T muted aria-hidden>▾</T>
      </Pressable>
    </FieldFrame>
  )
}

const styles = StyleSheet.create({
  select: { flexDirection: 'row', alignItems: 'center', gap: 8 },
  disabled: { opacity: 0.6 },
  list: { gap: 8 },
  name: { flex: 1, minWidth: 0 },
})
