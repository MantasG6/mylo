// Sheets used by more than one screen.
import { useEffect, useRef, useState, type ComponentProps, type FormEvent } from 'react'
import { api, today, type Goal, type Progress, type TargetUnit } from './api'
import { PERIODS, targetText } from './target'
import { Actions, Field, FormError, SelectField, Sheet, useAction } from './ui'
import { formatNumber, readAmount, tidyAmount, UNITS } from './units'

const submit = (fn: () => void) => (e: FormEvent) => { e.preventDefault(); fn() }

/** Input for an amount in a Unit. A text input, because a number input can't show grouping or the local separators. */
function AmountField({ label, unit, value, saved, onChange, ...field }: {
  label: string
  unit: TargetUnit
  value: string
  saved?: number // the stored amount: valid even with more decimals than the Unit allows
  onChange: (text: string) => void
} & Omit<ComponentProps<typeof Field>, 'label' | 'value' | 'onChange'>) {
  const ref = useRef<HTMLInputElement>(null)
  const read = readAmount(value, unit)
  const problem = read.value === saved ? '' : read.problem
  useEffect(() => ref.current?.setCustomValidity(problem), [problem])
  return (
    <Field {...field} ref={ref} label={UNITS[unit].label ? `${label} (${UNITS[unit].label})` : label}
      type="text" inputMode="decimal" autoComplete="off" required
      value={value} onChange={(e) => onChange(e.target.value)}
      onBlur={() => {
        const tidy = tidyAmount(value, unit)
        if (tidy !== value) onChange(tidy) // only a real change counts as typing
      }} />
  )
}

/** Log Progress for one Goal on an Effective Date (default today). */
export function LogSheet({ goal, onClose, onSaved }: {
  goal: Goal
  onClose: () => void
  onSaved?: (goalId: number, date: string, amount: number) => void
}) {
  const [date, setDate] = useState(today())
  const [amount, setAmount] = useState('')
  const [saved, setSaved] = useState<number>()
  const touched = useRef(false) // the user typed an Amount for this date: a late load must not overwrite it
  const load = useAction()
  const save = useAction()

  useEffect(() => {
    let stale = false // a later date change wins over this response
    if (date) load.run(async () => {
      try {
        const p = await api<Progress>('GET', `/goals/${goal.id}/progress/${date}`)
        if (!stale) setSaved(p.amount)
        if (!stale && !touched.current) setAmount(p.id ? formatNumber(p.amount, goal.targetUnit) : '')
      } catch (e) {
        if (!stale && !touched.current) setAmount('')
        throw e
      }
    })
    return () => { stale = true }
  }, [date])

  return (
    <Sheet title={goal.name} onClose={onClose}>
      <form onSubmit={submit(() => save.run(async () => {
        const p = await api<Progress>('PUT', `/goals/${goal.id}/progress/${date}`, { amount: readAmount(amount, goal.targetUnit).value })
        onSaved?.(goal.id, date, p.amount)
        onClose()
      }))}>
        <FormError error={load.error} fields={[]} onRetry={load.retry} />
        <FormError error={save.error} fields={['amount', 'effectiveDate']} onRetry={save.retry} />
        <Field label="Effective Date" name="effectiveDate" type="date" required max={today()}
          value={date} onChange={(e) => { touched.current = false; setSaved(undefined); setDate(e.target.value) }} error={save.error} />
        <AmountField label="Amount" name="amount" unit={goal.targetUnit} data-autofocus
          value={amount} saved={saved} onChange={(text) => { touched.current = true; setAmount(text) }} error={save.error} />
        <p className="hint">Replaces the amount for this day. 0 clears it.</p>
        <Actions busy={save.busy} disabled={load.busy} onCancel={onClose} />
      </form>
    </Sheet>
  )
}

const GOAL_FIELDS = ['name', 'target', 'targetUnit', 'targetPeriod']

/** Name, Target, Unit and Period inputs, shared by the Goal sheet and the Goal picker. */
function GoalFields({ goal, error }: { goal?: Goal; error: ReturnType<typeof useAction>['error'] }) {
  const [unit, setUnit] = useState(goal?.targetUnit ?? 'NONE')
  const [target, setTarget] = useState(goal ? formatNumber(goal.target, goal.targetUnit) : '')
  return (
    <>
      <Field label="Name" name="name" required maxLength={25} defaultValue={goal?.name} error={error} autoFocus data-autofocus />
      <AmountField label="Target" name="target" unit={unit} value={target} saved={goal?.target} onChange={setTarget} error={error} />
      <SelectField label="Unit" name="targetUnit" value={unit} error={error}
        onChange={(e) => {
          const next = e.target.value as TargetUnit
          setUnit(next)
          setTarget(tidyAmount(target, next)) // 20 becomes 20.00 for a currency
        }}
        options={Object.entries(UNITS).map(([value, { name }]) => [value, name])} />
      {goal && unit !== goal.targetUnit && <p className="hint">Amounts already logged keep their numbers.</p>}
      <SelectField label="Period" name="targetPeriod" defaultValue={goal?.targetPeriod ?? 'NONE'} error={error}
        options={Object.entries(PERIODS).map(([value, { name }]) => [value, name])} />
    </>
  )
}

const goalFromForm = (form: HTMLFormElement) => {
  const data = new FormData(form)
  const targetUnit = String(data.get('targetUnit')) as TargetUnit
  return {
    name: String(data.get('name')),
    target: readAmount(String(data.get('target')), targetUnit).value,
    targetUnit,
    targetPeriod: String(data.get('targetPeriod')),
  }
}

/** Create a Goal, or edit / delete an existing one. */
export function GoalSheet({ goal, onClose, onChanged }: { goal?: Goal; onClose: () => void; onChanged: () => void }) {
  const [confirming, setConfirming] = useState(false)
  const action = useAction()
  const done = () => { onChanged(); onClose() }

  if (goal && confirming) {
    return (
      <ConfirmSheet title={`Delete ${goal.name}?`} confirm="Delete Goal" onClose={() => setConfirming(false)}
        message="Deletes the Goal and all its Progress. Widgets showing it become Empty Widgets."
        onConfirm={async () => { await api('DELETE', `/goals/${goal.id}`); done() }} />
    )
  }
  return (
    <Sheet title={goal ? 'Edit Goal' : 'New Goal'} onClose={onClose}>
      <form onSubmit={(e) => {
        e.preventDefault()
        const body = goalFromForm(e.currentTarget)
        action.run(async () => {
          await (goal ? api('PATCH', `/goals/${goal.id}`, body) : api('POST', '/goals', body))
          done()
        })
      }}>
        <FormError error={action.error} fields={GOAL_FIELDS} onRetry={action.retry} />
        <GoalFields goal={goal} error={action.error} />
        <Actions busy={action.busy} onCancel={onClose} />
        {goal && <button type="button" className="danger" onClick={() => setConfirming(true)}>Delete Goal</button>}
      </form>
    </Sheet>
  )
}

/** Pick a Goal from the list, or create a new one and pick it. */
export function GoalPicker({ title, onClose, onPick }: { title: string; onClose: () => void; onPick: (goal: Goal) => Promise<void> }) {
  const [goals, setGoals] = useState<Goal[] | null>(null)
  const [creating, setCreating] = useState(false)
  const action = useAction()
  const created = useRef<Goal>(undefined) // kept so Retry after a failed pick doesn't create the Goal again

  useEffect(() => {
    action.run(async () => setGoals((await api<Goal[]>('GET', '/goals')).sort((a, b) => b.id - a.id)))
  }, [])

  const pick = (goal: Goal) => action.run(async () => { await onPick(goal); onClose() })

  return (
    <Sheet title={title} onClose={onClose}>
      {creating ? (
        <form onSubmit={(e) => {
          e.preventDefault()
          const body = goalFromForm(e.currentTarget)
          action.run(async () => {
            const goal = created.current ?? await api<Goal>('POST', '/goals', body)
            if (!created.current) setGoals((g) => [goal, ...(g ?? [])]) // listed right away, even if the pick fails
            created.current = goal
            await onPick(goal)
            onClose()
          })
        }}>
          <FormError error={action.error} fields={GOAL_FIELDS} onRetry={action.retry} />
          <GoalFields error={action.error} />
          <Actions busy={action.busy} onCancel={() => setCreating(false)} />
        </form>
      ) : (
        <>
          <FormError error={action.error} fields={[]} onRetry={action.retry} />
          <ul className="list">
            {goals?.map((g) => (
              <li key={g.id}>
                <button className="row" disabled={action.busy} onClick={() => pick(g)}>
                  <span>{g.name}</span><span className="muted num">{targetText(g)}</span>
                </button>
              </li>
            ))}
          </ul>
          {goals?.length === 0 && <p className="muted">No Goals yet</p>}
          <div className="actions">
            <button className="secondary" onClick={onClose}>Cancel</button>
            <button className="primary" onClick={() => { created.current = undefined; setCreating(true) }}>New Goal</button>
          </div>
        </>
      )}
    </Sheet>
  )
}

/** One-input sheet for creating or renaming a Workspace. */
export function NameSheet({ title, name = '', onClose, onSave }: {
  title: string
  name?: string
  onClose: () => void
  onSave: (name: string) => Promise<void>
}) {
  return (
    <Sheet title={title} onClose={onClose}>
      <NameForm name={name} onCancel={onClose} onSave={async (n) => { await onSave(n); onClose() }} />
    </Sheet>
  )
}

/** Workspace name form; also used inline for "Create your first Workspace". */
export function NameForm({ name = '', label = 'Save', onCancel, onSave }: {
  name?: string
  label?: string
  onCancel?: () => void
  onSave: (name: string) => Promise<void>
}) {
  const [value, setValue] = useState(name)
  const action = useAction()
  return (
    <form onSubmit={submit(() => action.run(() => onSave(value)))}>
      <FormError error={action.error} fields={['name']} onRetry={action.retry} />
      <Field label="Name" name="name" required maxLength={20} value={value} onChange={(e) => setValue(e.target.value)}
        error={action.error} placeholder="Daily" data-autofocus />
      {onCancel ? <Actions busy={action.busy} onCancel={onCancel} label={label} />
        : <button type="submit" className="primary" disabled={action.busy}>{action.busy ? 'Saving...' : label}</button>}
    </form>
  )
}

export function ConfirmSheet({ title, message, confirm, onClose, onConfirm }: {
  title: string
  message: string
  confirm: string
  onClose: () => void
  onConfirm: () => Promise<void>
}) {
  const action = useAction()
  return (
    <Sheet title={title} onClose={onClose}>
      <FormError error={action.error} fields={[]} onRetry={action.retry} />
      <p>{message}</p>
      <div className="actions">
        <button className="secondary" onClick={onClose}>Cancel</button>
        <button className="danger" disabled={action.busy} onClick={() => action.run(onConfirm)}>
          {action.busy ? 'Saving...' : confirm}
        </button>
      </div>
    </Sheet>
  )
}
