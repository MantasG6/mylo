import { useEffect, useState } from 'react'
import { api, type Goal } from './api'
import { GoalSheet, LogSheet } from './sheets'
import { targetText } from './target'
import { FormError, useAction } from './ui'

export function GoalsScreen({ onChanged }: { onChanged: () => void }) {
  const [goals, setGoals] = useState<Goal[] | null>(null)
  const [sheet, setSheet] = useState<{ kind: 'edit'; goal?: Goal } | { kind: 'log'; goal: Goal } | null>(null)
  const load = useAction()
  const reload = () => load.run(async () => setGoals((await api<Goal[]>('GET', '/goals')).sort((a, b) => b.id - a.id)))
  useEffect(() => { reload() }, [])
  const close = () => setSheet(null)
  const newGoal = <button className="primary" onClick={() => setSheet({ kind: 'edit' })}>+ New Goal</button>

  return (
    <div className="narrow">
      <header className="header">
        <h1>Goals</h1>
        {goals?.length !== 0 && newGoal}
      </header>
      <FormError error={load.error} fields={[]} onRetry={load.retry} />
      {goals === null && !load.error && <ul className="list">{[1, 2, 3].map((i) => <li key={i} className="placeholder" />)}</ul>}
      {goals?.length === 0 && <div className="empty"><p>No Goals yet</p>{newGoal}</div>}
      <ul className="list">
        {goals?.map((g) => (
          <li key={g.id} className="goal-row">
            <button className="row" onClick={() => setSheet({ kind: 'edit', goal: g })}>
              <span>{g.name}</span><span className="muted num">Target {targetText(g)}</span><span className="muted" aria-hidden>›</span>
            </button>
            <button className="secondary" onClick={() => setSheet({ kind: 'log', goal: g })}>Log</button>
          </li>
        ))}
      </ul>

      {sheet?.kind === 'edit' && <GoalSheet goal={sheet.goal} onClose={close} onChanged={() => { reload(); onChanged() }} />}
      {sheet?.kind === 'log' && <LogSheet goal={sheet.goal} onClose={close} />}
    </div>
  )
}
