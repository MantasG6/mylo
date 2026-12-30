import { useEffect, useRef, useState } from 'react'
import { api, ApiError, today, type Goal, type Progress, type ProgressTotal, type Widget, type Workspace } from './api'
import { ConfirmSheet, GoalPicker, LogSheet, NameSheet } from './sheets'
import { PERIODS, targetAmount } from './target'
import { FormError, Menu, useAction } from './ui'

type SheetState =
  | { kind: 'log'; goal: Goal }
  | { kind: 'pick'; widget?: Widget } // no widget = Add Widget
  | { kind: 'rename' }
  | { kind: 'delete' }

const dayPath = (goalId: number, date: string) => `/goals/${goalId}/progress/${date}`

/** Where a tile's amount comes from: the day itself, or the total of the Period around it. */
const amountPath = (goal: Goal, day: string) =>
  dayPath(goal.id, day) + (goal.targetPeriod === 'NONE' || goal.targetPeriod === 'DAY' ? '' : '/total')

export function WorkspaceScreen({ workspace, onChanged, onSwitch }: {
  workspace: Workspace
  onChanged: () => Promise<void> // re-fetches the Workspaces; never throws (App shows refresh errors)
  onSwitch: () => void
}) {
  const [sheet, setSheet] = useState<SheetState | null>(null)
  const day = useToday()
  const [amounts, setAmounts] = useState<Record<string, number | undefined>>({}) // by path, so a new day or Period starts empty
  const requests = useRef(new Map<string, { done: boolean }>()) // latest request per path; responses to older ones are dropped
  const [saves, setSaves] = useState(0) // each saved Progress makes the totals load again
  const [pastLog, setPastLog] = useState<{ goalId: number; text: string } | null>(null) // feedback for ~3s
  const load = useAction() // amounts
  const removal = useAction()
  const widgets = [...workspace.widgets].sort((a, b) => a.position - b.position)
  const pathList = [...new Set(widgets.flatMap((w) => (w.content ? [amountPath(w.content, day)] : [])))].join(' ')
  const close = () => setSheet(null)

  // Loads every amount that is missing or out of date. The latest run covers them all, so its error and Retry do too;
  // with nothing missing it sends nothing and clears an error whose tile is gone.
  useEffect(() => {
    const paths = pathList ? pathList.split(' ') : []
    const missing = () => paths.filter((path) => !requests.current.get(path)?.done)
    load.run(async () => {
      const found = await Promise.all(missing().map(loadAmount))
      if (found.includes(false)) await onChanged() // its tile becomes an Empty Widget
    })
  }, [pathList, saves])
  useEffect(() => {
    if (!pastLog) return
    const t = setTimeout(() => setPastLog(null), 3000)
    return () => clearTimeout(t)
  }, [pastLog])

  /** False when the Goal was deleted elsewhere. */
  async function loadAmount(path: string) {
    const request = { done: false }
    const isLatest = () => requests.current.get(path) === request
    requests.current.set(path, request)
    try {
      const { amount } = await api<Progress | ProgressTotal>('GET', path)
      if (isLatest()) {
        request.done = true
        setAmounts((a) => ({ ...a, [path]: amount }))
      }
      return true
    } catch (e) {
      if (isLatest()) setAmounts((a) => ({ ...a, [path]: undefined })) // don't keep showing a total from before a save
      if (e instanceof ApiError && e.status === 404) return false
      throw e
    }
  }

  function progressSaved(goalId: number, date: string, amount: number) {
    const path = dayPath(goalId, date)
    requests.current.set(path, { done: true })
    setAmounts((a) => ({ ...a, [path]: amount }))
    for (const p of requests.current.keys()) {
      if (p.startsWith(`/goals/${goalId}/`) && p.endsWith('/total')) requests.current.delete(p)
    }
    setSaves((n) => n + 1)
    if (date === today()) return
    const label = new Date(`${date}T00:00`).toLocaleDateString(undefined, { day: 'numeric', month: 'short' })
    setPastLog({ goalId, text: `Logged ${amount} for ${label}` })
  }

  async function pickGoal(goal: Goal, widget?: Widget) {
    if (widget) {
      await api('PATCH', `/widgets/${widget.id}`, { contentId: goal.id })
    } else {
      const position = Math.max(0, ...widgets.map((w) => w.position)) + 1
      await api('POST', '/widgets', { type: 'GOAL', workspaceId: workspace.id, contentId: goal.id, position })
    }
    await onChanged()
  }

  return (
    <>
      <header className="header">
        <h1>
          <button className="switch" onClick={onSwitch}>{workspace.name} <span aria-hidden>▾</span></button>
          <span className="plain">{workspace.name}</span>
        </h1>
        <Menu label="Workspace menu" items={[
          ['Rename', () => setSheet({ kind: 'rename' })],
          ['Delete Workspace', () => setSheet({ kind: 'delete' }), true],
        ]} />
      </header>
      {/* Separate, so a failed removal never hides a failed amount, and each Retry repeats only its own request. */}
      <FormError error={removal.error} fields={[]} onRetry={removal.retry} />
      <FormError error={load.error} fields={[]} onRetry={load.retry} />

      <div className="grid">
        {widgets.map((w) => {
          const goal = w.content
          const menu = (
            <Menu label="Widget menu" items={[
              ['Change Goal', () => setSheet({ kind: 'pick', widget: w })],
              ['Remove from Workspace', () => removal.run(async () => { await api('DELETE', `/widgets/${w.id}`); await onChanged() }), true],
            ]} />
          )
          if (!goal) {
            return (
              <div key={w.id} className="tile dashed">
                {menu}
                <p>Goal was deleted</p>
                <button className="secondary" onClick={() => setSheet({ kind: 'pick', widget: w })}>Choose Goal</button>
              </div>
            )
          }
          const amount = amounts[amountPath(goal, day)] // undefined while loading
          const done = amount !== undefined && amount >= goal.target
          const pct = amount === undefined || amount < 0 ? 0 : // older Progress can be negative
            goal.target > 0 ? Math.min(100, (amount / goal.target) * 100) : 100
          return (
            <div key={w.id} className="tile">
              {menu}
              <h3>{goal.name}</h3>
              <p className="num muted">{PERIODS[goal.targetPeriod].soFar}: <strong className="amount">{amount ?? '–'}</strong> / {targetAmount(goal)}</p>
              <div className="bar">
                <div className={done ? 'full' : ''} style={{ width: `${pct}%` }} />
              </div>
              {pastLog?.goalId === goal.id && <p className="hint" role="status">{pastLog.text}</p>}
              <button className="primary" onClick={() => setSheet({ kind: 'log', goal })}>Log</button>
            </div>
          )
        })}
        <button className="tile dashed add" onClick={() => setSheet({ kind: 'pick' })}>
          <strong>+ Add Widget</strong>
          {widgets.length === 0 && <span>Add a Goal to keep yourself accountable</span>}
        </button>
      </div>

      {sheet?.kind === 'log' && (
        <LogSheet goal={sheet.goal} onClose={close} onSaved={progressSaved} />
      )}
      {sheet?.kind === 'pick' && (
        <GoalPicker title={sheet.widget ? 'Choose Goal' : 'Add Widget'} onClose={close}
          onPick={(goal) => pickGoal(goal, sheet.widget)} />
      )}
      {sheet?.kind === 'rename' && (
        <NameSheet title="Rename Workspace" name={workspace.name} onClose={close}
          onSave={async (name) => { await api('PATCH', `/workspaces/${workspace.id}`, { name }); await onChanged() }} />
      )}
      {sheet?.kind === 'delete' && (
        <ConfirmSheet title={`Delete ${workspace.name}?`} message="Widgets are removed; Goals are kept."
          confirm="Delete Workspace" onClose={close}
          onConfirm={async () => { await api('DELETE', `/workspaces/${workspace.id}`); await onChanged(); location.hash = '#/' }} />
      )}
    </>
  )
}

/** Today's date, re-checked every minute and when the tab becomes visible, so tiles roll over at midnight. */
function useToday() {
  const [day, setDay] = useState(today)
  useEffect(() => {
    const check = () => setDay(today())
    const timer = setInterval(check, 60_000)
    addEventListener('visibilitychange', check)
    return () => { clearInterval(timer); removeEventListener('visibilitychange', check) }
  }, [])
  return day
}
