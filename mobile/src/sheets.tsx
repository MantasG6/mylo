// The contents of the sheets. The screen that opens one puts it in its <Sheet>.
import { useEffect, useRef, useState, type ComponentProps } from 'react'
import { View } from 'react-native'
import { api, type Goal, type Progress, type TargetPeriod, type TargetUnit, type Workspace } from './api'
import { today } from './dates'
import { DateField } from './DateField'
import { SelectField } from './SelectField'
import { PERIODS, targetText } from './target'
import { Actions, Button, Field, FormError, Row, rowStyles, T } from './ui'
import { formatNumber, readAmount, tidyAmount, UNITS } from './units'
import { useAction } from './useAction'
import { checkAmount, checkName, hasErrors, type Invalid } from './validation'

type Action = ReturnType<typeof useAction>

/** Messages for one field: from the check before sending, otherwise from the API. */
const messagesFor = (field: string, invalid: Invalid, action: Action) => {
  const message = invalid[field]
  return message ? [message] : action.error?.errors?.[field]
}

/** Input for an amount in a Unit, which the label names. */
function AmountField({ label, unit, value, onChangeText, ...field }: {
  unit: TargetUnit
  value: string
  onChangeText: (text: string) => void
} & Omit<ComponentProps<typeof Field>, 'value' | 'onChangeText' | 'inputMode' | 'autoComplete' | 'onBlur'>) {
  return (
    <Field {...field} label={UNITS[unit].label ? `${label} (${UNITS[unit].label})` : label}
      inputMode="decimal" autoComplete="off" value={value} onChangeText={onChangeText}
      onBlur={() => {
        const tidy = tidyAmount(value, unit)
        if (tidy !== value) onChangeText(tidy) // only a real change counts as typing
      }} />
  )
}

/** Log Progress for one Goal on an Effective Date (default today). */
export function LogForm({ goal, onClose, onSaved }: {
  goal: Goal
  onClose: () => void
  onSaved?: (day: string, amount: number) => void
}) {
  const [day, setDay] = useState(today)
  const [amount, setAmount] = useState('')
  const [saved, setSaved] = useState<number>() // stored for this day
  const [invalid, setInvalid] = useState<Invalid>({})
  const touched = useRef(false) // the user typed an Amount for this day: a late load must not overwrite it
  const load = useAction()
  const save = useAction()

  useEffect(() => {
    let stale = false // a later day change wins over this response
    if (day) load.run(async () => {
      try {
        const p = await api<Progress>('GET', `/goals/${goal.id}/progress/${day}`)
        if (!stale) setSaved(p.amount)
        if (!stale && !touched.current) setAmount(p.id ? formatNumber(p.amount, goal.targetUnit) : '')
      } catch (e) {
        if (!stale && !touched.current) setAmount('')
        throw e
      }
    })
    return () => { stale = true }
  }, [day])

  function submit() {
    if (save.busy || load.busy) return
    const problems: Invalid = {
      effectiveDate: !day ? 'Choose a day' : day > today() ? 'Choose today or an earlier day' : undefined,
      amount: checkAmount(amount, goal.targetUnit, saved),
    }
    setInvalid(problems)
    if (hasErrors(problems)) return
    save.run(async () => {
      const p = await api<Progress>('PUT', `/goals/${goal.id}/progress/${day}`, { amount: readAmount(amount, goal.targetUnit).value })
      onSaved?.(day, p.amount)
      onClose()
    })
  }

  return (
    <>
      <FormError error={load.error} onRetry={load.retry} />
      <FormError error={save.error} fields={['amount', 'effectiveDate']} onRetry={submit} />
      <DateField label="Effective Date" value={day} max={today()} messages={messagesFor('effectiveDate', invalid, save)}
        onChange={(d) => { touched.current = false; setInvalid({}); setSaved(undefined); setDay(d) }} />
      <AmountField label="Amount" first unit={goal.targetUnit} value={amount} messages={messagesFor('amount', invalid, save)}
        onChangeText={(text) => { touched.current = true; setAmount(text) }} onSubmitEditing={submit} />
      <T size="hint" muted>Replaces the amount for this day. 0 clears it.</T>
      <Actions>
        <Button label="Cancel" onPress={onClose} />
        <Button label={save.busy ? 'Saving...' : 'Save'} variant="primary" disabled={save.busy || load.busy} onPress={submit} />
      </Actions>
    </>
  )
}

const GOAL_FIELDS = ['name', 'target', 'targetUnit', 'targetPeriod']

/** Name, Target, Unit and Period inputs with their state and checks, shared by the Goal sheet and the Goal picker. */
function useGoalFields(action: Action, onSubmit: () => void, goal?: Goal) {
  const [name, setName] = useState(goal?.name ?? '')
  const [target, setTarget] = useState(goal ? formatNumber(goal.target, goal.targetUnit) : '')
  const [targetUnit, setTargetUnit] = useState<TargetUnit>(goal?.targetUnit ?? 'NONE')
  const [targetPeriod, setTargetPeriod] = useState<TargetPeriod>(goal?.targetPeriod ?? 'NONE')
  const [invalid, setInvalid] = useState<Invalid>({})
  return {
    /** The request body, or undefined after showing what is wrong. */
    read() {
      const problems = { name: checkName(name, 25), target: checkAmount(target, targetUnit, goal?.target) }
      setInvalid(problems)
      if (!hasErrors(problems)) return { name: name.trim(), target: readAmount(target, targetUnit).value, targetUnit, targetPeriod }
    },
    render: (editable = true) => (
      <>
        <Field label="Name" first value={name} onChangeText={setName} editable={editable}
          messages={messagesFor('name', invalid, action)} onSubmitEditing={onSubmit} />
        <AmountField label="Target" unit={targetUnit} value={target} onChangeText={setTarget} editable={editable}
          messages={messagesFor('target', invalid, action)} onSubmitEditing={onSubmit} />
        <SelectField label="Unit" value={targetUnit} options={UNITS} disabled={!editable}
          messages={messagesFor('targetUnit', invalid, action)}
          onChange={(unit) => {
            setTargetUnit(unit)
            setTarget((text) => tidyAmount(text, unit)) // 20 becomes 20.00 for a currency
            setInvalid({}) // another Unit allows other decimals
          }} />
        {goal && targetUnit !== goal.targetUnit && <T size="hint" muted>Amounts already logged keep their numbers.</T>}
        <SelectField label="Period" value={targetPeriod} options={PERIODS} disabled={!editable} onChange={setTargetPeriod}
          messages={messagesFor('targetPeriod', invalid, action)} />
      </>
    ),
  }
}

/** Create a Goal, or edit an existing one. */
export function GoalForm({ goal, onClose, onSaved, onDelete }: {
  goal?: Goal
  onClose: () => void
  onSaved: () => void
  onDelete: () => void
}) {
  const action = useAction()
  const fields = useGoalFields(action, submit, goal)

  function submit() {
    if (action.busy) return
    const body = fields.read()
    if (body) action.run(async () => {
      await (goal ? api('PATCH', `/goals/${goal.id}`, body) : api('POST', '/goals', body))
      onSaved()
    })
  }

  return (
    <>
      <FormError error={action.error} fields={GOAL_FIELDS} onRetry={submit} />
      {fields.render()}
      <Actions>
        <Button label="Cancel" onPress={onClose} />
        <Button label={action.busy ? 'Saving...' : 'Save'} variant="primary" disabled={action.busy} onPress={submit} />
      </Actions>
      {goal && <Button label="Delete Goal" variant="danger" onPress={onDelete} />}
    </>
  )
}

/** Pick a Goal from the list, or create a new one and pick it. */
export function GoalPicker({ onClose, onPick }: { onClose: () => void; onPick: (goal: Goal) => Promise<void> }) {
  const [goals, setGoals] = useState<Goal[] | null>(null)
  const [creating, setCreating] = useState(false)
  const action = useAction()

  // Adds to the list, so that a slow first load keeps a Goal created meanwhile.
  const add = (more: Goal[]) => setGoals((listed) =>
    [...more, ...(listed ?? []).filter((g) => !more.some(({ id }) => id === g.id))].sort((a, b) => b.id - a.id))

  useEffect(() => {
    action.run(async () => add(await api<Goal[]>('GET', '/goals')))
  }, [])

  const pick = (goal: Goal) => action.run(async () => { await onPick(goal); onClose() })

  if (creating) {
    return <NewGoalForm onPick={onPick} onClose={onClose} onCancel={() => setCreating(false)}
      onCreated={(goal) => add([goal])} />
  }
  return (
    <>
      <FormError error={action.error} onRetry={action.retry} />
      {!!goals?.length && (
        <View role="list" style={{ gap: 8 }}>
          {goals.map((g) => (
            <View role="listitem" key={g.id}>
              <Row disabled={action.busy} onPress={() => pick(g)}>
                <T style={rowStyles.name}>{g.name}</T><T muted style={rowStyles.target}>{targetText(g)}</T>
              </Row>
            </View>
          ))}
        </View>
      )}
      {goals?.length === 0 && <T muted>No Goals yet</T>}
      <Actions>
        <Button label="Cancel" first onPress={onClose} />
        <Button label="New Goal" variant="primary" disabled={action.busy && goals !== null} onPress={() => setCreating(true)} />
      </Actions>
    </>
  )
}

/** The picker's inline form: creates the Goal, then picks it. */
function NewGoalForm({ onPick, onClose, onCancel, onCreated }: {
  onPick: (goal: Goal) => Promise<void>
  onClose: () => void
  onCancel: () => void
  onCreated: (goal: Goal) => void // it is listed right away, even if the pick fails
}) {
  const [created, setCreated] = useState<Goal>() // kept so Retry after a failed pick doesn't create the Goal again
  const action = useAction()
  const fields = useGoalFields(action, submit)

  function submit() {
    if (action.busy) return
    const body = fields.read()
    if (body) action.run(async () => {
      const goal = created ?? await api<Goal>('POST', '/goals', body)
      if (!created) {
        setCreated(goal)
        onCreated(goal)
      }
      await onPick(goal)
      onClose()
    })
  }

  return (
    <>
      <FormError error={action.error} fields={GOAL_FIELDS} onRetry={submit} />
      {fields.render(!created)}
      <Actions>
        <Button label="Cancel" disabled={action.busy} onPress={onCancel} />
        <Button label={action.busy ? 'Saving...' : 'Save'} variant="primary" disabled={action.busy} onPress={submit} />
      </Actions>
    </>
  )
}

/** Workspace name form, in a sheet or inline for "Create your first Workspace". */
export function NameForm({ name = '', label = 'Save', onCancel, onSave }: {
  name?: string
  label?: string
  onCancel?: () => void
  onSave: (name: string) => Promise<void>
}) {
  const [value, setValue] = useState(name)
  const [invalid, setInvalid] = useState<Invalid>({})
  const action = useAction()

  function submit() {
    if (action.busy) return
    const problems = { name: checkName(value, 20) }
    setInvalid(problems)
    if (!hasErrors(problems)) action.run(() => onSave(value.trim()))
  }

  const save = <Button label={action.busy ? 'Saving...' : label} variant="primary" disabled={action.busy} onPress={submit} />
  return (
    <>
      <FormError error={action.error} fields={['name']} onRetry={submit} />
      <Field label="Name" first placeholder="Daily" value={value} onChangeText={setValue}
        messages={messagesFor('name', invalid, action)} onSubmitEditing={submit} />
      {onCancel ? <Actions><Button label="Cancel" onPress={onCancel} />{save}</Actions> : save}
    </>
  )
}

/** The question before something is deleted. */
export function Confirm({ message, confirm, onClose, onConfirm }: {
  message: string
  confirm: string
  onClose: () => void
  onConfirm: () => Promise<void>
}) {
  const action = useAction()
  return (
    <>
      <FormError error={action.error} onRetry={action.retry} />
      <T>{message}</T>
      <Actions>
        <Button label="Cancel" first onPress={onClose} />
        <Button label={action.busy ? 'Saving...' : confirm} variant="danger" disabled={action.busy} onPress={() => action.run(onConfirm)} />
      </Actions>
    </>
  )
}

/** Action rows, used instead of a popover menu. */
export function Menu({ items, onClose }: {
  items: { label: string; onPress: () => void; danger?: boolean }[]
  onClose: () => void
}) {
  return (
    <>
      {items.map(({ label, onPress, danger }, i) => (
        <Row key={label} first={i === 0} onPress={onPress}><T danger={danger}>{label}</T></Row>
      ))}
      <Actions><Button label="Cancel" onPress={onClose} /></Actions>
    </>
  )
}

/** The Workspace switcher on phones. */
export function WorkspaceList({ workspaces, currentId, onPick, onNew, onClose }: {
  workspaces: Workspace[]
  currentId?: number
  onPick: (id: number) => void
  onNew: () => void
  onClose: () => void
}) {
  return (
    <>
      <View role="list" style={{ gap: 8 }}>
        {workspaces.map((w, i) => (
          <View role="listitem" key={w.id}>
            <Row first={i === 0} active={w.id === currentId} onPress={() => onPick(w.id)}><T>{w.name}</T></Row>
          </View>
        ))}
      </View>
      <Actions>
        <Button label="Cancel" onPress={onClose} />
        <Button label="+ New Workspace" onPress={onNew} />
      </Actions>
    </>
  )
}
