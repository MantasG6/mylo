import { Link, Slot, usePathname, useRouter } from 'expo-router'
import { StatusBar } from 'expo-status-bar'
import { useEffect, useRef, useState } from 'react'
import { Pressable, ScrollView, StyleSheet, View } from 'react-native'
import { useSafeAreaInsets } from 'react-native-safe-area-context'
import Svg, { Circle, Path } from 'react-native-svg'
import { api, type Workspace } from '../src/api'
import '../src/focus-ring.css'
import { Sheet } from '../src/Sheet'
import { NameForm, WorkspaceList } from '../src/sheets'
import { colors, radius, touch, useLayout } from '../src/theme'
import { Button, Heading, T } from '../src/ui'
import { useAction } from '../src/useAction'
import { WorkspacesContext } from '../src/workspaces'

/** The frame around every screen: bottom bar on phones, sidebar from 768 px. Loads the Workspaces for all of them. */
export default function Layout() {
  const { wide } = useLayout()
  const insets = useSafeAreaInsets()
  const router = useRouter()
  const pathname = usePathname()
  const [workspaces, setWorkspaces] = useState<Workspace[] | null>(null)
  const [stale, setStale] = useState(false) // the last refresh failed
  const [sheet, setSheet] = useState<{ kind: 'switch' | 'new' } | null>(null)
  const openSheet = useRef(sheet) // for code that runs after a request
  openSheet.current = sheet
  const load = useAction()
  const latest = useRef(0) // an older response must not replace a newer one

  const refresh = () => load.run(async () => {
    const id = ++latest.current
    try {
      const loaded = await api<Workspace[]>('GET', '/workspaces')
      if (id !== latest.current) return
      setWorkspaces(loaded.sort((a, b) => a.id - b.id))
      setStale(false)
    } catch (e) {
      if (id === latest.current) setStale(true)
      throw e
    }
  })
  useEffect(() => { refresh() }, [])

  const onGoals = pathname === '/goals'
  const current = workspaces?.find((w) => pathname === `/w/${w.id}`)
  const [lastId, setLastId] = useState<number>()
  if (current && current.id !== lastId) setLastId(current.id)
  const lastViewed = workspaces?.find((w) => w.id === lastId) ?? workspaces?.[0]

  // Browser Back leaves the switcher's screen. New Workspace stays open, because it may hold typed text.
  useEffect(() => { setSheet((open) => (open?.kind === 'switch' ? null : open)) }, [pathname])

  // Only the sheet that asked: a slow save must not close one that was opened meanwhile.
  const close = () => setSheet((open) => (open === sheet ? null : open))

  async function createWorkspace(name: string) {
    const created = await api<Workspace>('POST', '/workspaces', { name })
    await refresh()
    if (openSheet.current !== sheet) return // closed meanwhile: do not take the user away from what they do now
    close()
    router.navigate(`/w/${created.id}`)
  }

  return (
    <WorkspacesContext.Provider value={{
      workspaces: stale ? null : workspaces,
      busy: load.busy,
      failed: load.error !== null,
      refresh,
      retry: load.retry,
      openSwitcher: () => setSheet({ kind: 'switch' }),
    }}>
      <StatusBar style="dark" />
      <View style={[styles.app, wide && styles.appWide]}>
        {wide && (
          <View role="navigation" style={[styles.sidebar, { paddingTop: 24 + insets.top }]}>
            <ScrollView contentContainerStyle={styles.sidebarBody}>
              <Heading level={2} style={styles.sidebarTitle}>Workspaces</Heading>
              {workspaces?.map((w) => (
                <SidebarLink key={w.id} href={`/w/${w.id}`} active={w.id === current?.id}>{w.name}</SidebarLink>
              ))}
              <Button label="+ New Workspace" onPress={() => setSheet({ kind: 'new' })} />
              <View style={styles.divider} />
              <SidebarLink href="/goals" active={onGoals}>Goals</SidebarLink>
            </ScrollView>
          </View>
        )}
        <View role="main" style={styles.main}><Slot /></View>
        {!wide && (
          <View role="navigation" style={[styles.bottomBar, { height: 56 + insets.bottom, paddingBottom: insets.bottom }]}>
            <Tab href={lastViewed ? `/w/${lastViewed.id}` : '/'} label="Workspace" active={!onGoals} />
            <Tab href="/goals" label="Goals" active={onGoals} />
          </View>
        )}
      </View>

      {sheet && (
        <Sheet title={sheet.kind === 'switch' ? 'Workspaces' : 'New Workspace'} onClose={close}>
          {sheet.kind === 'switch' ? (
            <WorkspaceList workspaces={workspaces ?? []} currentId={current?.id} onNew={() => setSheet({ kind: 'new' })}
              onPick={(id) => { close(); router.navigate(`/w/${id}`) }} onClose={close} />
          ) : (
            <NameForm onCancel={close} onSave={createWorkspace} />
          )}
        </Sheet>
      )}
    </WorkspacesContext.Provider>
  )
}

type Href = '/' | '/goals' | `/w/${number}`

function SidebarLink({ href, active, children }: { href: Href; active: boolean; children: string }) {
  const [hovered, setHovered] = useState(false) // Link asChild drops a style function, so no ({ hovered }) => here
  return (
    <Link href={href} asChild>
      <Pressable {...{ 'aria-current': active ? 'page' : undefined }} onHoverIn={() => setHovered(true)} onHoverOut={() => setHovered(false)}
        style={StyleSheet.flatten([styles.link, hovered && styles.linkHover, active && styles.linkActive])}>
        <T strong={active} style={active && styles.activeText}>{children}</T>
      </Pressable>
    </Link>
  )
}

function Tab({ href, label, active }: { href: Href; label: 'Workspace' | 'Goals'; active: boolean }) {
  const color = active ? colors.primary : colors.muted
  return (
    <Link href={href} asChild>
      <Pressable style={styles.tab} {...{ 'aria-current': active ? 'page' : undefined }}>
        <Svg width={22} height={22} viewBox="0 0 24 24" fill="none" stroke={color} strokeWidth={2} aria-hidden>
          {label === 'Workspace' ? <Path d="M4 4h7v7H4zM13 4h7v7h-7zM4 13h7v7H4zM13 13h7v7h-7z" />
            : <><Circle cx={12} cy={12} r={8} /><Circle cx={12} cy={12} r={3} /></>}
        </Svg>
        <T size="hint" style={{ color }}>{label}</T>
      </Pressable>
    </Link>
  )
}

const styles = StyleSheet.create({
  app: { flex: 1, backgroundColor: colors.bg },
  appWide: { flexDirection: 'row' },
  main: { flex: 1 },
  bottomBar: { flexDirection: 'row', backgroundColor: colors.surface, borderTopWidth: 1, borderTopColor: colors.border },
  tab: { flex: 1, alignItems: 'center', justifyContent: 'center', gap: 2 },
  sidebar: { width: 240, backgroundColor: colors.surface, borderRightWidth: 1, borderRightColor: colors.border },
  sidebarBody: { gap: 4, paddingHorizontal: 12, paddingBottom: 24 },
  sidebarTitle: { fontSize: 13, lineHeight: 18, color: colors.muted, paddingHorizontal: 12, paddingBottom: 4 },
  divider: { height: 1, backgroundColor: colors.border, marginVertical: 12 },
  link: { minHeight: touch, justifyContent: 'center', paddingHorizontal: 12, paddingVertical: 4, borderRadius: radius.control },
  linkHover: { backgroundColor: colors.bg },
  linkActive: { backgroundColor: colors.primarySoft },
  activeText: { color: colors.primary },
})
