import { useEffect, useState } from 'react'
import { StyleSheet, View } from 'react-native'
import { api, type Goal } from '../src/api'
import { LoadingRows, Screen } from '../src/Screen'
import { Sheet } from '../src/Sheet'
import { Confirm, GoalForm, LogForm } from '../src/sheets'
import { Button, FormError, Heading, Row, T } from '../src/ui'
import { useAction } from '../src/useAction'
import { useWorkspaces } from '../src/workspaces'

type SheetState = { kind: 'edit'; goal?: Goal } | { kind: 'delete' | 'log'; goal: Goal }

export default function GoalsScreen() {
  const { refresh } = useWorkspaces()
  const [goals, setGoals] = useState<Goal[] | null>(null)
  const [sheet, setSheet] = useState<SheetState | null>(null)
  const load = useAction()
  const reload = () => load.run(async () => setGoals((await api<Goal[]>('GET', '/goals')).sort((a, b) => b.id - a.id)))
  useEffect(() => { reload() }, [])

  const close = () => setSheet(null)
  const changed = () => { reload(); refresh(); close() } // tiles show Goal names
  const newGoal = <Button label="+ New Goal" variant="primary" onPress={() => setSheet({ kind: 'edit' })} />

  return (
    <Screen maxWidth={640}>
      <View style={styles.header}>
        <Heading level={1}>Goals</Heading>
        {goals?.length !== 0 && newGoal}
      </View>
      <FormError error={load.error} onRetry={load.retry} />
      {goals === null && !load.error && <LoadingRows />}
      {goals?.length === 0 && <View style={styles.empty}><T>No Goals yet</T>{newGoal}</View>}
      {!!goals?.length && (
        <View role="list" style={styles.list}>
          {goals.map((g) => (
            <View role="listitem" key={g.id} style={styles.item}>
              <Row onPress={() => setSheet({ kind: 'edit', goal: g })} style={styles.grow}>
                <T style={styles.grow}>{g.name}</T><T muted>Target {g.target}</T><T muted aria-hidden>›</T>
              </Row>
              <Button label="Log" onPress={() => setSheet({ kind: 'log', goal: g })} style={styles.log} />
            </View>
          ))}
        </View>
      )}

      {sheet && (
        <Sheet title={titleOf(sheet)} onClose={sheet.kind === 'delete' ? () => setSheet({ kind: 'edit', goal: sheet.goal }) : close}>
          {sheet.kind === 'edit' && <GoalForm goal={sheet.goal} onClose={close} onSaved={changed}
            onDelete={() => sheet.goal && setSheet({ kind: 'delete', goal: sheet.goal })} />}
          {sheet.kind === 'delete' && <Confirm confirm="Delete Goal" onClose={() => setSheet({ kind: 'edit', goal: sheet.goal })}
            message="Deletes the Goal and all its Progress. Widgets showing it become Empty Widgets."
            onConfirm={async () => { await api('DELETE', `/goals/${sheet.goal.id}`); changed() }} />}
          {sheet.kind === 'log' && <LogForm goal={sheet.goal} onClose={close} />}
        </Sheet>
      )}
    </Screen>
  )
}

function titleOf({ kind, goal }: SheetState): string {
  if (!goal) return 'New Goal'
  return kind === 'edit' ? 'Edit Goal' : kind === 'delete' ? `Delete ${goal.name}?` : goal.name
}

const styles = StyleSheet.create({
  header: { flexDirection: 'row', alignItems: 'center', justifyContent: 'space-between', gap: 8, minHeight: 44 },
  empty: { alignItems: 'center', gap: 16, marginVertical: 32 },
  list: { gap: 8 },
  item: { flexDirection: 'row', gap: 8 },
  grow: { flex: 1, minWidth: 0 },
  log: { minHeight: 56 },
})
