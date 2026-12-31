import { useEffect, useRef, useState } from 'react'
import { StyleSheet, View } from 'react-native'
import { api, type Goal } from '../src/api'
import { LoadingRows, Screen } from '../src/Screen'
import { Sheet } from '../src/Sheet'
import { Confirm, GoalForm, LogForm } from '../src/sheets'
import { targetText } from '../src/target'
import { Button, FormError, Heading, Row, rowStyles, T } from '../src/ui'
import { useAction } from '../src/useAction'
import { useWorkspaces } from '../src/workspaces'

type SheetState = { kind: 'edit'; goal?: Goal } | { kind: 'delete' | 'log'; goal: Goal }

export default function GoalsScreen() {
  const { refresh, failed } = useWorkspaces()
  const [goals, setGoals] = useState<Goal[] | null>(null)
  const [sheet, setSheet] = useState<SheetState | null>(null)
  const load = useAction()
  const latest = useRef(0) // an older response must not replace a newer one
  const reload = () => load.run(async () => {
    const id = ++latest.current
    const loaded = await api<Goal[]>('GET', '/goals')
    if (id === latest.current) setGoals(loaded.sort((a, b) => b.id - a.id))
  })
  useEffect(() => { reload() }, [])

  // Only the sheet that asked: a slow save must not close one that was opened meanwhile.
  const close = () => setSheet((open) => (open === sheet ? null : open))
  const changed = () => { reload(); refresh() } // tiles show Goal names
  const remove = async (goal: Goal) => {
    await api('DELETE', `/goals/${goal.id}`)
    changed()
    setSheet((open) => (open?.goal?.id === goal.id ? null : open)) // also when Cancel already led back to Edit Goal
  }
  const newGoal = <Button label="+ New Goal" variant="primary" onPress={() => setSheet({ kind: 'edit' })} />

  return (
    <Screen maxWidth={640} onRetry={reload}>
      <View style={styles.header}>
        <Heading level={1}>Goals</Heading>
        {goals?.length !== 0 && newGoal}
      </View>
      {/* Without a connection both loads fail: the Screen's banner is then the only one */}
      <FormError error={failed ? null : load.error} onRetry={load.retry} />
      {goals === null && !load.error && <LoadingRows />}
      {goals?.length === 0 && <View style={styles.empty}><T>No Goals yet</T>{newGoal}</View>}
      {!!goals?.length && (
        <View role="list" style={styles.list}>
          {goals.map((g) => (
            <View role="listitem" key={g.id} style={styles.item}>
              <Row onPress={() => setSheet({ kind: 'edit', goal: g })} style={styles.grow}>
                <T style={rowStyles.name}>{g.name}</T><T muted style={rowStyles.target}>Target {targetText(g)}</T><T muted aria-hidden>›</T>
              </Row>
              <Button label="Log" onPress={() => setSheet({ kind: 'log', goal: g })} style={styles.log} />
            </View>
          ))}
        </View>
      )}

      {sheet && (
        <Sheet title={titleOf(sheet)} onClose={sheet.kind === 'delete' ? () => setSheet({ kind: 'edit', goal: sheet.goal }) : close}>
          {sheet.kind === 'edit' && <GoalForm goal={sheet.goal} onClose={close} onSaved={() => { changed(); close() }}
            onDelete={() => sheet.goal && setSheet({ kind: 'delete', goal: sheet.goal })} />}
          {sheet.kind === 'delete' && <Confirm confirm="Delete Goal" onClose={() => setSheet({ kind: 'edit', goal: sheet.goal })}
            message="Deletes the Goal and all its Progress. Widgets showing it become Empty Widgets."
            onConfirm={() => remove(sheet.goal)} />}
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
