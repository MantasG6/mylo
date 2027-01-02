// The Effective Date on Android and iOS, with the platform's own picker. DateField.web.tsx is the web version.
import DateTimePicker, { DateTimePickerAndroid } from '@react-native-community/datetimepicker'
import { Platform, Pressable, StyleSheet, View } from 'react-native'
import { fromDay, toDay } from './dates'
import { colors } from './theme'
import { FieldFrame, fieldStyles, T } from './ui'

export type DateFieldProps = {
  label: string
  value: string // YYYY-MM-DD, or '' while it is not a complete date (web only)
  max: string
  onChange: (day: string) => void
  messages?: string[]
  disabled?: boolean
}

export function DateField({ label, value, max, onChange, messages, disabled }: DateFieldProps) {
  const picker = {
    value: fromDay(value),
    maximumDate: fromDay(max),
    onValueChange: (_: unknown, date: Date) => onChange(toDay(date)),
  }
  return (
    <FieldFrame label={label} messages={messages}>
      {Platform.OS === 'ios' ? (
        <View style={styles.ios}>
          <DateTimePicker {...picker} disabled={disabled} mode="date" display="compact" themeVariant="light" accentColor={colors.primary} accessibilityLabel={label} />
        </View>
      ) : (
        <Pressable role="button" disabled={disabled} onPress={() => DateTimePickerAndroid.open({ ...picker, mode: 'date' })}
          aria-label={`${label}, ${format(value)}`}
          style={[fieldStyles.input, styles.android, !!messages?.length && fieldStyles.invalid, disabled && fieldStyles.disabled]}>
          <T>{format(value)}</T>
        </Pressable>
      )}
    </FieldFrame>
  )
}

const format = (day: string) => fromDay(day).toLocaleDateString(undefined, { day: 'numeric', month: 'short', year: 'numeric' })

const styles = StyleSheet.create({
  ios: { alignItems: 'flex-start', minHeight: 44, justifyContent: 'center' },
  android: { justifyContent: 'center' },
})
