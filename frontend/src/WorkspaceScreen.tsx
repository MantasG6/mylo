import { useEffect, useState } from 'react'
import { api, ApiError, today, type Goal, type Progress, type Widget, type Workspace } from './api'
import { ConfirmSheet, GoalPicker, LogSheet, NameSheet } from './sheets'
import { targetText } from './target'
import { FormError, Menu, useAction } from './ui'
import { formatAmount, formatNumber, UNITS } from './units'

type SheetState =
  | { kind: 'log'; goal: Goal }
  | { kind: 'pick'; widget?: Widget } // no widget = Add Widget
  | { kind: 'rename' }
  | { kind: 'delete' }

export function WorkspaceScreen({ workspace, onChanged, onSwitch }: {
  workspace: Workspace
  onChanged: () => Promise<void> // re-fetches the Workspaces; never throws (App shows refresh errors)
  onSwitch: () => void
}) {
  const [sheet, setSheet] = useState<SheetState | null>(null)
  const day = useToday()
  const [progress, setProgress] = useState({ day, amounts: {} as Record<number, number> }) // amount by Goal id for `day`
  const amounts = progress.day === day ? progress.amounts : {}
  const [pastLog, setPastLog] = useState<{ goalId: number; text: string } | null>(null) // feedback for ~3s
  const page = useAction() // progress loading and Widget removal; errors show above the grid
  const widgets = [...workspace.widgets].sort((a, b) => a.position - b.position)
  const goalIds = [...new Set(widgets.flatMap((w) => (w.content ? [w.content.id] : [])))]
  const close = () => setSheet(null)

  useEffect(() => {
    const missing = goalIds.filter((id) => !(id in amounts))
    if (missing.length) page.run(async () => {
      const results = await Promise.all(missing.map((id) =>
        api<Progress>('GET', `/goals/${id}/progress/${day}`).catch((e) => {
          if (e instanceof ApiError && e.status === 404) return null // the Goal was deleted elsewhere
          throw e
        })))
      const loaded = Object.fromEntries(missing.flatMap((id, i) => {
        const result = results[i]
        return result ? [[id, result.amount]] : []
      }))
      setProgress((p) => p.day > day ? p // a newer day started meanwhile
        : { day, amounts: p.day === day ? { ...loaded, ...p.amounts } : loaded }) // amounts saved meanwhile are newer
      if (results.includes(null)) await onChanged() // its tile becomes an Empty Widget
    })
  }, [goalIds.join(), day])
  useEffect(() => {
    if (!pastLog) return
    const t = setTimeout(() => setPastLog(null), 3000)
    return () => clearTimeout(t)
  }, [pastLog])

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
      <FormError error={page.error} fields={[]} onRetry={page.retry} />

      <div className="grid">
        {widgets.map((w) => {
          const goal = w.content
          const menu = (
            <Menu label="Widget menu" items={[
              ['Change Goal', () => setSheet({ kind: 'pick', widget: w })],
              ['Remove from Workspace', () => page.run(async () => { await api('DELETE', `/widgets/${w.id}`); await onChanged() }), true],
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
          const amount = amounts[goal.id] // undefined while loading
          const done = amount !== undefined && amount >= goal.target
          const pct = amount === undefined || amount < 0 ? 0 : // older Progress can be negative
            goal.target > 0 ? Math.min(100, (amount / goal.target) * 100) : 100
          const unit = goal.targetUnit
          const daily = goal.targetPeriod === 'NONE' || goal.targetPeriod === 'DAY' // only then today's amount can be held against the Target
          // Before "/ 20 pages" the Unit is left out, except a currency's sign.
          const write = daily && !UNITS[unit].currency ? formatNumber : formatAmount
          return (
            <div key={w.id} className="tile">
              {menu}
              <h3>{goal.name}</h3>
              <p className="num muted">
                Today: <strong className="amount">{amount === undefined ? '–' : write(amount, unit)}</strong>
                {daily && ` / ${formatAmount(goal.target, unit)}`}
              </p>
              {daily ? (
                <div className="bar">
                  <div className={done ? 'full' : ''} style={{ width: `${pct}%` }} />
                </div>
              ) : <p className="num muted">Target {targetText(goal)}</p>}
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
        <LogSheet goal={sheet.goal} onClose={close}
          onSaved={(goalId, date, amount) => {
            if (date === day) return setProgress((p) => ({ day, amounts: { ...(p.day === day ? p.amounts : {}), [goalId]: amount } }))
            const label = new Date(`${date}T00:00`).toLocaleDateString(undefined, { day: 'numeric', month: 'short' })
            setPastLog({ goalId, text: `Logged ${formatAmount(amount, sheet.goal.targetUnit)} for ${label}` })
          }} />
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
