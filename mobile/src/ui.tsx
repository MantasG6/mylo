// The few shared UI pieces from the spec: text, buttons, rows, fields and errors.
import { useId, type ComponentRef, type ReactNode, type Ref } from 'react'
import { Platform, Pressable, StyleSheet, Text, TextInput, View, type StyleProp, type TextInputProps, type TextStyle, type ViewStyle } from 'react-native'
import type { ApiError } from './api'
import { useFirstFocus } from './firstFocus'
import { colors, fonts, radius, touch } from './theme'

/** Body text unless told otherwise. */
export function T({ size = 'body', muted, danger, strong, style, children, ...rest }: {
  size?: keyof typeof fonts
  muted?: boolean
  danger?: boolean
  strong?: boolean
  style?: StyleProp<TextStyle>
  children: ReactNode
  role?: 'alert' | 'status'
  'aria-hidden'?: boolean
}) {
  return (
    <Text {...rest} style={[styles.text, fonts[size], muted && styles.muted, danger && styles.danger, strong && styles.strong, style]}>
      {children}
    </Text>
  )
}

/** h1 is a screen title, h2 and h3 are tile and sheet titles. */
export function Heading({ level, children, style }: { level: 1 | 2 | 3; children: ReactNode; style?: StyleProp<TextStyle> }) {
  return (
    <Text role="heading" {...{ 'aria-level': level }} style={[styles.text, level === 1 ? fonts.screen : fonts.title, style]}>
      {children}
    </Text>
  )
}

export function Button({ label, onPress, variant = 'secondary', disabled, first, style }: {
  label: string
  onPress: () => void
  variant?: 'primary' | 'secondary' | 'danger'
  disabled?: boolean
  first?: boolean // focused first when its sheet opens
  style?: StyleProp<ViewStyle>
}) {
  const ref = useFirstFocus<ComponentRef<typeof View>>(first)
  return (
    <Pressable ref={ref} role="button" disabled={disabled} onPress={onPress}
      style={({ pressed, hovered }: { pressed: boolean; hovered?: boolean }) => [
        styles.button,
        variant === 'primary' && { backgroundColor: pressed || hovered ? colors.primaryHover : colors.primary },
        variant === 'secondary' && [styles.secondary, pressed && styles.pressed],
        variant === 'danger' && pressed && styles.pressed,
        disabled && styles.disabled,
        style,
      ]}>
      <T strong danger={variant === 'danger'} style={variant === 'primary' && styles.onPrimary}>{label}</T>
    </Pressable>
  )
}

/** A button that shows one character; `label` says what it does. */
export function IconButton({ label, icon, onPress, disabled, style }: {
  label: string
  icon: string
  onPress: () => void
  disabled?: boolean
  style?: StyleProp<ViewStyle>
}) {
  return (
    <Pressable role="button" aria-label={label} disabled={disabled} onPress={onPress} style={[styles.icon, disabled && styles.disabled, style]}>
      <T strong style={styles.iconText}>{icon}</T>
    </Pressable>
  )
}

/** The kebab button; it opens a sheet with action rows. */
export const MenuButton = (props: { label: string; onPress: () => void; style?: StyleProp<ViewStyle> }) => <IconButton icon="⋮" {...props} />

/** A bordered row that can be pressed: a Goal, a Workspace or a menu action. */
export function Row({ onPress, disabled, active, first, style, children }: {
  onPress: () => void
  disabled?: boolean
  active?: boolean
  first?: boolean
  style?: StyleProp<ViewStyle>
  children: ReactNode
}) {
  const ref = useFirstFocus<ComponentRef<typeof View>>(first)
  return (
    <Pressable ref={ref} role="button" disabled={disabled} onPress={onPress}
      {...(Platform.OS === 'web' ? { 'aria-current': active ? 'true' : undefined } : { 'aria-selected': active })}
      style={({ pressed, hovered }: { pressed: boolean; hovered?: boolean }) => [
        styles.row, (pressed || hovered) && styles.pressed, active && styles.active, disabled && styles.disabled, style,
      ]}>
      {children}
    </Pressable>
  )
}

/** A Goal in a Row: when both don't fit, the name and the Target wrap in proportion to their length. */
export const rowStyles = StyleSheet.create({
  name: { flexGrow: 1, flexShrink: 1, minWidth: 0 },
  target: { flexShrink: 1, minWidth: 0, textAlign: 'right' },
})

/** Look of a Widget's tile; the kebab button goes in its top right corner. */
export const tileStyles = StyleSheet.create({
  tile: {
    flexGrow: 1,
    minHeight: 120,
    gap: 8,
    padding: 16,
    backgroundColor: colors.surface,
    borderWidth: 1,
    borderColor: colors.border,
    borderRadius: radius.tile,
  },
  besideMenu: { paddingRight: 40 },
  menu: { position: 'absolute', top: 4, right: 4 },
})

/** Look of a field's input, shared with DateField and SelectField. */
export const fieldStyles = StyleSheet.create({
  field: { gap: 4 },
  input: {
    height: touch,
    paddingHorizontal: 12,
    borderWidth: 1,
    borderColor: colors.border,
    borderRadius: radius.control,
    backgroundColor: colors.surface,
    color: colors.text,
    fontSize: 15,
  },
  invalid: { borderColor: colors.danger },
  disabled: { opacity: 0.6 },
})

/** The label above an input and the messages below it. */
export function FieldFrame({ label, messages, messagesId, children }: { label: string; messages?: string[]; messagesId?: string; children: ReactNode }) {
  return (
    <View style={fieldStyles.field}>
      <T size="hint" muted>{label}</T>
      {children}
      {!!messages?.length && (
        <View nativeID={messagesId} role="alert">{messages.map((m) => <T key={m} size="hint" danger>{m}</T>)}</View>
      )}
    </View>
  )
}

export function Field({ label, messages, first, after, inputRef, ...input }: {
  label: string
  messages?: string[]
  first?: boolean
  after?: ReactNode // beside the input
  inputRef?: Ref<ComponentRef<typeof TextInput>>
} & TextInputProps) {
  const ref = useFirstFocus<ComponentRef<typeof TextInput>>(first)
  const messagesId = useId()
  const invalid = !!messages?.length
  return (
    <FieldFrame label={label} messages={messages} messagesId={messagesId}>
      <View style={styles.inputRow}>
        <TextInput ref={inputRef ?? ref} aria-label={label} placeholderTextColor={colors.muted}
          enterKeyHint="done" blurOnSubmit={false}
          {...(Platform.OS === 'web' && invalid && { 'aria-invalid': true, 'aria-describedby': messagesId })}
          {...input} style={[fieldStyles.input, styles.grow, invalid && fieldStyles.invalid, input.editable === false && fieldStyles.disabled]} />
        {after}
      </View>
    </FieldFrame>
  )
}

export function Banner({ onRetry }: { onRetry: () => void }) {
  return (
    <View role="alert" style={styles.banner}>
      <T danger style={styles.grow}>Can't reach Mylo</T>
      <Button label="Retry" onPress={onRetry} />
    </View>
  )
}

/** Error shown above a form. Field errors (400 `errors` for one of `fields`) are shown under the field instead. */
export function FormError({ error, fields = [], onRetry }: { error: ApiError | null; fields?: string[]; onRetry: () => void }) {
  if (!error) return null
  if (error.status === 0 || error.status >= 500) return <Banner onRetry={onRetry} />
  if (error.status === 409) return <T danger role="alert">That Position is taken - try again</T>
  const other = Object.entries(error.errors ?? {}).filter(([field]) => !fields.includes(field)).flatMap(([, m]) => m)
  if (error.errors && Object.keys(error.errors).length > 0 && other.length === 0) return null
  return <T danger role="alert">{other.length ? other.join(' ') : error.detail ?? 'Something went wrong'}</T>
}

/** Cancel / Save row at the end of a sheet. */
export function Actions({ children }: { children: ReactNode }) {
  return <View style={styles.actions}>{children}</View>
}

const styles = StyleSheet.create({
  text: { color: colors.text, fontVariant: ['tabular-nums'] },
  muted: { color: colors.muted },
  danger: { color: colors.danger },
  strong: { fontWeight: '600' },
  grow: { flex: 1, minWidth: 0 },
  button: {
    minHeight: touch,
    paddingHorizontal: 16,
    alignItems: 'center',
    justifyContent: 'center',
    borderRadius: radius.control,
    borderWidth: 1,
    borderColor: 'transparent',
  },
  secondary: { backgroundColor: colors.surface, borderColor: colors.border },
  onPrimary: { color: colors.surface },
  pressed: { backgroundColor: colors.bg },
  disabled: { opacity: 0.6 },
  inputRow: { flexDirection: 'row', gap: 4 },
  icon: { width: touch, height: touch, alignItems: 'center', justifyContent: 'center', borderRadius: radius.control },
  iconText: { fontSize: 20, lineHeight: 24 },
  row: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 12,
    minHeight: 56,
    paddingHorizontal: 16,
    paddingVertical: 8,
    backgroundColor: colors.surface,
    borderWidth: 1,
    borderColor: colors.border,
    borderRadius: radius.control,
  },
  active: { backgroundColor: colors.primarySoft },
  banner: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 12,
    paddingVertical: 8,
    paddingLeft: 16,
    paddingRight: 8,
    backgroundColor: colors.dangerSoft,
    borderRadius: radius.control,
  },
  actions: { flexDirection: 'row', justifyContent: 'flex-end', gap: 8 },
})
