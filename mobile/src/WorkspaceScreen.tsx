import { useEffect, useState } from 'react'
import { Pressable, StyleSheet, View } from 'react-native'
import { api, ApiError, type Goal, type Progress, type Widget, type Workspace } from './api'
import { fromDay, useToday } from './dates'
import { Grid, LoadingTiles, Screen } from './Screen'
import { Sheet } from './Sheet'
import { Confirm, GoalPicker, LogForm, Menu, NameForm } from './sheets'
import { targetText } from './target'
import { colors, fonts, radius, useLayout } from './theme'
import { Button, FormError, Heading, MenuButton, T } from './ui'
import { formatAmount, formatNumber, UNITS } from './units'
import { useAction } from './useAction'
import { useWorkspaces } from './workspaces'

type SheetState =
  | { kind: 'menu' }
  | { kind: 'widgetMenu'; widget: Widget }
  | { kind: 'log'; goal: Goal }
  | { kind: 'pick'; widget?: Widget } // no widget = Add Widget
  | { kind: 'rename' }
  | { kind: 'delete' }

export function WorkspaceScreen({ workspace }: { workspace: Workspace }) {
  const { wide } = useLayout()
  const { stale, failed, refresh, openSwitcher } = useWorkspaces()
  const [sheet, setSheet] = useState<SheetState | null>(null)
  const day = useToday()
  const [progress, setProgress] = useState({ day, amounts: {} as Record<number, number> }) // amount by Goal id for `day`
  const amounts = progress.day === day ? progress.amounts : {}
  const [pastLog, setPastLog] = useState<{ goalId: number; text: string } | null>(null) // feedback for ~3s
  const load = useAction() // today's Progress
  const removal = useAction()
  const widgets = [...workspace.widgets].sort((a, b) => a.position - b.position)
  const goalIds = [...new Set(widgets.flatMap((w) => (w.content ? [w.content.id] : [])))]
  // Only the sheet that asked: a slow save must not close one that was opened meanwhile.
  const close = () => setSheet((open) => (open === sheet ? null : open))

  useEffect(() => {
    if (stale) return // hidden: a failure here would show no Retry until the Workspaces are back
    const missing = goalIds.filter((id) => !(id in amounts))
    if (missing.length) load.run(async () => {
      const results = await Promise.all(missing.map((id) =>
        api<Progress>('GET', `/goals/${id}/progress/${day}`).catch((e) => {
          if (e instanceof ApiError && e.status === 404) return null // the Goal was deleted elsewhere
          throw e
        })))
      const loaded: Record<number, number> = {}
      results.forEach((result, i) => { if (result) loaded[missing[i]] = result.amount })
      setProgress((p) => p.day > day ? p // a newer day started meanwhile
        : { day, amounts: p.day === day ? { ...loaded, ...p.amounts } : loaded }) // amounts saved meanwhile are newer
      if (results.includes(null)) await refresh() // its tile becomes an Empty Widget
    })
  }, [goalIds.join(), day, stale])
  useEffect(() => {
    if (!pastLog) return
    const timer = setTimeout(() => setPastLog(null), 3000)
    return () => clearTimeout(timer)
  }, [pastLog])

  function onLogged(goal: Goal, date: string, amount: number) {
    if (date === day) {
      setProgress((p) => ({ day, amounts: { ...(p.day === day ? p.amounts : {}), [goal.id]: amount } }))
    } else {
      const label = fromDay(date).toLocaleDateString(undefined, { day: 'numeric', month: 'short' })
      setPastLog({ goalId: goal.id, text: `Logged ${formatAmount(amount, goal.targetUnit)} for ${label}` })
    }
  }

  async function pickGoal(goal: Goal, widget?: Widget) {
    try {
      if (widget) {
        await api('PATCH', `/widgets/${widget.id}`, { contentId: goal.id })
      } else {
        const position = Math.max(0, ...widgets.map((w) => w.position)) + 1
        await api('POST', '/widgets', { type: 'GOAL', workspaceId: workspace.id, contentId: goal.id, position })
      }
    } catch (e) {
      // The Position was taken elsewhere. A phone has no reload button, so fetch the Widgets for the next try.
      if (e instanceof ApiError && e.status === 409) await refresh()
      throw e
    }
    await refresh()
  }

  const remove = (widget: Widget) => {
    close()
    removal.run(async () => { await api('DELETE', `/widgets/${widget.id}`); await refresh() })
  }

  return (
    <Screen>
      {/* Possibly stale tiles are hidden, not unmounted: an open sheet keeps its typed text and its way back to the button */}
      {stale && !failed && <LoadingTiles />}
      <View style={[styles.page, stale && styles.hidden]}>
        <View style={styles.header}>
          {wide ? <View style={styles.grow}><Heading level={1}>{workspace.name}</Heading></View> : (
            <View role="heading" {...{ 'aria-level': 1 }} style={styles.grow}>
              <Pressable role="button" onPress={openSwitcher} style={styles.switcher}>
                <T style={fonts.screen}>{workspace.name} <T aria-hidden style={fonts.screen}>▾</T></T>
              </Pressable>
            </View>
          )}
          <MenuButton label="Workspace menu" onPress={() => setSheet({ kind: 'menu' })} />
        </View>
        <FormError error={removal.error} onRetry={removal.retry} />
        <FormError error={load.error} onRetry={load.retry} />

        <Grid>
          {[
            ...widgets.map((w) => (
              <WidgetTile key={w.id} widget={w} amount={w.content ? amounts[w.content.id] : undefined}
                note={w.content && pastLog?.goalId === w.content.id ? pastLog.text : undefined}
                onMenu={() => setSheet({ kind: 'widgetMenu', widget: w })}
                onPick={() => setSheet({ kind: 'pick', widget: w })}
                onLog={(goal) => setSheet({ kind: 'log', goal })} />
            )),
            <Pressable key="add" role="button" onPress={() => setSheet({ kind: 'pick' })} style={[styles.tile, styles.dashed, styles.add]}>
              <T strong muted>+ Add Widget</T>
              {widgets.length === 0 && <T muted style={styles.centre}>Add a Goal to keep yourself accountable</T>}
            </Pressable>,
          ]}
        </Grid>
      </View>

      {sheet && (
        <Sheet title={titleOf(sheet, workspace)} onClose={close}>
          {sheet.kind === 'menu' && <Menu onClose={close} items={[
            { label: 'Rename', onPress: () => setSheet({ kind: 'rename' }) },
            { label: 'Delete Workspace', onPress: () => setSheet({ kind: 'delete' }), danger: true },
          ]} />}
          {sheet.kind === 'widgetMenu' && <Menu onClose={close} items={[
            { label: 'Change Goal', onPress: () => setSheet({ kind: 'pick', widget: sheet.widget }) },
            { label: 'Remove from Workspace', onPress: () => remove(sheet.widget), danger: true },
          ]} />}
          {sheet.kind === 'log' && <LogForm goal={sheet.goal} onClose={close} onSaved={(date, amount) => onLogged(sheet.goal, date, amount)} />}
          {sheet.kind === 'pick' && <GoalPicker onClose={close} onPick={(goal) => pickGoal(goal, sheet.widget)} />}
          {sheet.kind === 'rename' && <NameForm name={workspace.name} onCancel={close} onSave={async (name) => {
            await api('PATCH', `/workspaces/${workspace.id}`, { name })
            await refresh()
            close()
          }} />}
          {sheet.kind === 'delete' && <Confirm message="Widgets are removed; Goals are kept." confirm="Delete Workspace"
            onClose={close} onConfirm={async () => {
              await api('DELETE', `/workspaces/${workspace.id}`)
              await refresh() // this route then finds no Workspace and goes to the first one
              close() // still here if the refresh failed
            }} />}
        </Sheet>
      )}
    </Screen>
  )
}

function titleOf(sheet: SheetState, workspace: Workspace): string {
  switch (sheet.kind) {
    case 'menu': return workspace.name
    case 'widgetMenu': return sheet.widget.content?.name ?? 'Empty Widget'
    case 'log': return sheet.goal.name
    case 'pick': return sheet.widget ? 'Choose Goal' : 'Add Widget'
    case 'rename': return 'Rename Workspace'
    case 'delete': return `Delete ${workspace.name}?`
  }
}

function WidgetTile({ widget, amount, note, onMenu, onPick, onLog }: {
  widget: Widget
  amount?: number // undefined while loading
  note?: string
  onMenu: () => void
  onPick: () => void
  onLog: (goal: Goal) => void
}) {
  const goal = widget.content
  if (!goal) {
    return (
      <View style={[styles.tile, styles.dashed]}>
        <T muted style={styles.besideMenu}>Goal was deleted</T>
        <Button label="Choose Goal" onPress={onPick} style={styles.tileButton} />
        <MenuButton label="Widget menu" onPress={onMenu} style={styles.menu} />
      </View>
    )
  }
  const done = amount !== undefined && amount >= goal.target
  const percent = amount === undefined || amount < 0 ? 0 : // older Progress can be negative
    goal.target > 0 ? Math.min(100, (amount / goal.target) * 100) : 100
  const unit = goal.targetUnit
  const daily = goal.targetPeriod === 'NONE' || goal.targetPeriod === 'DAY' // only then today's amount can be held against the Target
  // Before "/ 20 pages" the Unit is left out, except a currency's sign.
  const write = daily && !UNITS[unit].currency ? formatNumber : formatAmount
  return (
    <View style={styles.tile}>
      <Heading level={3} style={styles.besideMenu}>{goal.name}</Heading>
      <T muted>
        Today: <T style={fonts.title}>{amount === undefined ? '–' : write(amount, unit)}</T>{daily && ` / ${formatAmount(goal.target, unit)}`}
      </T>
      {daily ? (
        <View style={styles.bar}>
          <View style={[styles.fill, { width: `${percent}%` }, done && styles.done]} />
        </View>
      ) : <T muted>Target {targetText(goal)}</T>}
      {note && <T size="hint" muted role="status">{note}</T>}
      <Button label="Log" variant="primary" onPress={() => onLog(goal)} style={styles.tileButton} />
      <MenuButton label="Widget menu" onPress={onMenu} style={styles.menu} />
    </View>
  )
}

const styles = StyleSheet.create({
  page: { gap: 16 },
  hidden: { display: 'none' },
  grow: { flex: 1, minWidth: 0 },
  centre: { textAlign: 'center' },
  header: { flexDirection: 'row', alignItems: 'center', gap: 8, minHeight: 44 },
  switcher: { alignSelf: 'flex-start', maxWidth: '100%', minHeight: 44, justifyContent: 'center' },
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
  dashed: { backgroundColor: 'transparent', borderStyle: 'dashed', borderColor: colors.dashed },
  add: { alignItems: 'center', justifyContent: 'center' },
  besideMenu: { paddingRight: 40 },
  menu: { position: 'absolute', top: 4, right: 4 },
  tileButton: { alignSelf: 'flex-start', marginTop: 'auto' },
  bar: { height: 8, borderRadius: radius.bar, backgroundColor: colors.border, overflow: 'hidden' },
  fill: { height: '100%', borderRadius: radius.bar, backgroundColor: colors.primary },
  done: { backgroundColor: colors.success },
})
