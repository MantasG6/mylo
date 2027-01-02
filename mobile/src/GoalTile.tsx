// A Widget that shows a Goal: its amount on one Effective Date, and the fields to log Progress for that day.
import { useEffect, useRef, useState, type ComponentRef } from 'react'
import { Keyboard, Platform, StyleSheet, TextInput, View } from 'react-native'
import { AmountField } from './AmountField'
import { api, ApiError, type Goal, type Progress } from './api'
import { DateField } from './DateField'
import { fromDay } from './dates'
import { targetText } from './target'
import { colors, fonts, radius } from './theme'
import { Button, FormError, Heading, IconButton, MenuButton, T, tileStyles } from './ui'
import { formatAmount, formatNumber, readAmount, UNITS } from './units'
import { useAction } from './useAction'
import { checkAmount } from './validation'

/** Saved amounts by Goal and day, shared by all tiles. */
export type Amounts = Record<string, number>
export const amountKey = (goalId: number, day: string) => `${goalId}/${day}`

export function GoalTile({ goal, today, amounts, onAmount, stale, refresh, onMenu }: {
  goal: Goal
  today: string
  amounts: Amounts
  onAmount: (goalId: number, day: string, amount: number, loaded?: boolean) => void
  stale: boolean
  refresh: () => Promise<void>
  onMenu: () => void
}) {
  const unit = goal.targetUnit
  const [day, setDay] = useState(today)
  const [draft, setDraft] = useState<string | null>(null) // unsaved text
  const [invalid, setInvalid] = useState<string>()
  const amountInput = useRef<ComponentRef<typeof TextInput>>(null)
  const load = useAction()
  const save = useAction()

  const dayProblem = !day ? 'Choose a day' : day > today ? 'Choose today or an earlier day' : undefined
  const saved = dayProblem ? undefined : amounts[amountKey(goal.id, day)] // undefined until loaded
  const loaded = saved !== undefined
  const text = loaded ? draft ?? formatNumber(saved, unit) : ''
  const typed = readAmount(text, unit).value
  const changed = loaded && draft !== null && typed !== saved // also when the text is no number
  const current = Number.isNaN(typed) ? saved ?? 0 : typed // what the arrows count from
  const locked = !loaded || save.busy

  function chooseDay(next: string) {
    setDay(next)
    setDraft(null)
    setInvalid(undefined)
    save.reset()
  }

  function setText(next: string) {
    setDraft(loaded && next === formatNumber(saved, unit) ? null : next)
    setInvalid(undefined)
    save.reset()
  }

  // Rounded, because 0.1 + 1 is not exactly 1.1.
  const step = (by: number) => setText(formatNumber(Math.max(0, Math.round((current + by) * 1000) / 1000), unit))

  /** Runs a request for the Goal. If that was deleted elsewhere, its tile becomes an Empty Widget. */
  const orRefresh = async (request: () => Promise<void>) => {
    try {
      await request()
    } catch (e) {
      if (!(e instanceof ApiError && e.status === 404)) throw e
      await refresh()
    }
  }

  useEffect(() => {
    if (!changed && !save.busy) chooseDay(today)
  }, [today])

  useEffect(() => {
    if (stale || dayProblem || loaded) return // stale: the tile is hidden, so nobody would see a failure
    load.run(() => orRefresh(async () => {
      const progress = await api<Progress>('GET', `/goals/${goal.id}/progress/${day}`)
      onAmount(goal.id, day, progress.amount, true)
    }))
  }, [goal.id, day, dayProblem, stale])

  function submit() {
    if (!changed || save.busy) return
    const problem = checkAmount(text, unit)
    setInvalid(problem)
    if (problem) return
    // Written as leaving the field would. Otherwise a click on Retry changes the text, which removes Retry mid-click.
    setDraft(formatNumber(typed, unit))
    if (Platform.OS !== 'web') Keyboard.dismiss()
    // Pressed with the keyboard: Submit and Retry disappear, and the focus would go with them.
    else if (document.activeElement?.matches(':focus-visible')) amountInput.current?.focus()
    save.run(() => orRefresh(async () => {
      const progress = await api<Progress>('PUT', `/goals/${goal.id}/progress/${day}`, { amount: typed })
      onAmount(goal.id, day, progress.amount)
      setDraft(null)
    }))
  }

  const daily = goal.targetPeriod === 'NONE' || goal.targetPeriod === 'DAY' // only then a day's amount can be held against the Target
  // Before "/ 20 pages" the Unit is left out, except a currency's sign.
  const write = daily && !UNITS[unit].currency ? formatNumber : formatAmount
  const done = loaded && saved >= goal.target
  const percent = !loaded || saved < 0 ? 0 : // older Progress can be negative
    goal.target > 0 ? Math.min(100, (saved / goal.target) * 100) : 100
  const dayLabel = day === today ? 'Today: '
    : day ? `${fromDay(day).toLocaleDateString(undefined, { day: 'numeric', month: 'short' })}: ` : ''

  return (
    <View role="group" aria-label={goal.name} style={tileStyles.tile}>
      <Heading level={3} style={tileStyles.besideMenu}>{goal.name}</Heading>
      <MenuButton label="Widget menu" onPress={onMenu} style={tileStyles.menu} />
      <View aria-live="polite">
        <T muted>
          {dayLabel}<T style={fonts.title}>{loaded ? write(saved, unit) : '–'}</T>{daily && ` / ${formatAmount(goal.target, unit)}`}
        </T>
      </View>
      {daily ? (
        <View style={styles.bar}>
          <View style={[styles.fill, { width: `${percent}%` }, done && styles.done]} />
        </View>
      ) : <T muted>Target {targetText(goal)}</T>}
      <DateField label="Effective Date" value={day} max={today} disabled={save.busy} onChange={chooseDay}
        messages={dayProblem ? [dayProblem] : undefined} />
      <AmountField label="Amount" inputRef={amountInput} unit={unit} value={text} onChangeText={setText} onSubmitEditing={submit}
        editable={!locked} selectTextOnFocus
        messages={!changed ? undefined : invalid ? [invalid] : save.error?.errors?.amount}
        after={
          <>
            <IconButton label="Decrease by 1" icon="▾" disabled={locked || current <= 0} onPress={() => step(-1)} style={styles.arrow} />
            <IconButton label="Increase by 1" icon="▴" disabled={locked} onPress={() => step(1)} style={styles.arrow} />
          </>
        } />
      {!loaded && !dayProblem && <FormError error={load.error} onRetry={load.retry} />}
      {changed && <FormError error={save.error} fields={['amount']} onRetry={submit} />}
      {changed && (
        <Button label={save.busy ? 'Saving...' : 'Submit'} variant="primary" disabled={save.busy} onPress={submit} style={styles.submit} />
      )}
    </View>
  )
}

const styles = StyleSheet.create({
  bar: { height: 8, borderRadius: radius.bar, backgroundColor: colors.border, overflow: 'hidden' },
  fill: { height: '100%', borderRadius: radius.bar, backgroundColor: colors.primary },
  done: { backgroundColor: colors.success },
  arrow: { borderWidth: 1, borderColor: colors.border },
  submit: { alignSelf: 'flex-start' },
})
