import { Fragment, useState } from 'react'
import { Pressable, StyleSheet, View } from 'react-native'
import { api, ApiError, type Goal, type Widget, type Workspace } from './api'
import { useToday } from './dates'
import { amountKey, GoalTile, type Amounts } from './GoalTile'
import { Grid, LoadingTiles, Screen } from './Screen'
import { Sheet } from './Sheet'
import { Confirm, GoalPicker, Menu, NameForm } from './sheets'
import { colors, fonts, useLayout } from './theme'
import { Button, FormError, Heading, MenuButton, T, tileStyles } from './ui'
import { useAction } from './useAction'
import { useWorkspaces } from './workspaces'

type SheetState =
  | { kind: 'menu' }
  | { kind: 'widgetMenu'; widget: Widget }
  | { kind: 'pick'; widget?: Widget } // no widget = Add Widget
  | { kind: 'rename' }
  | { kind: 'delete' }

export function WorkspaceScreen({ workspace }: { workspace: Workspace }) {
  const { wide } = useLayout()
  const { stale, failed, refresh, openSwitcher } = useWorkspaces()
  const [sheet, setSheet] = useState<SheetState | null>(null)
  const today = useToday()
  const [amounts, setAmounts] = useState<Amounts>({})
  const removal = useAction()
  const widgets = [...workspace.widgets].sort((a, b) => a.position - b.position)
  // Only the sheet that asked: a slow save must not close one that was opened meanwhile.
  const close = () => setSheet((open) => (open === sheet ? null : open))

  const onAmount = (goalId: number, day: string, amount: number, loaded = false) => setAmounts((known) => {
    const key = amountKey(goalId, day)
    return loaded && key in known ? known : { ...known, [key]: amount } // an amount saved meanwhile is newer
  })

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

        <Grid>
          {[
            ...widgets.map((w) => {
              const onMenu = () => setSheet({ kind: 'widgetMenu', widget: w })
              return (
                <Fragment key={w.id}>
                  {/* By Goal: another Goal starts afresh */}
                  {w.content ? <GoalTile key={w.content.id} goal={w.content} today={today} amounts={amounts} onAmount={onAmount}
                    stale={stale} refresh={refresh} onMenu={onMenu} />
                    : <EmptyTile onMenu={onMenu} onPick={() => setSheet({ kind: 'pick', widget: w })} />}
                </Fragment>
              )
            }),
            <Pressable key="add" role="button" onPress={() => setSheet({ kind: 'pick' })} style={[tileStyles.tile, styles.dashed, styles.add]}>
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
    case 'pick': return sheet.widget ? 'Choose Goal' : 'Add Widget'
    case 'rename': return 'Rename Workspace'
    case 'delete': return `Delete ${workspace.name}?`
  }
}

function EmptyTile({ onMenu, onPick }: { onMenu: () => void; onPick: () => void }) {
  return (
    <View style={[tileStyles.tile, styles.dashed]}>
      <T muted style={tileStyles.besideMenu}>Goal was deleted</T>
      <MenuButton label="Widget menu" onPress={onMenu} style={tileStyles.menu} />
      <Button label="Choose Goal" onPress={onPick} style={styles.chooseGoal} />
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
  dashed: { backgroundColor: 'transparent', borderStyle: 'dashed', borderColor: colors.dashed },
  add: { alignItems: 'center', justifyContent: 'center' },
  chooseGoal: { alignSelf: 'flex-start', marginTop: 'auto' },
})
