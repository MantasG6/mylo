import { Redirect, useLocalSearchParams } from 'expo-router'
import { LoadingTiles, Screen } from '../../src/Screen'
import { useWorkspaces } from '../../src/workspaces'
import { WorkspaceScreen } from '../../src/WorkspaceScreen'

export default function WorkspaceRoute() {
  const { id } = useLocalSearchParams<{ id: string }>()
  const { workspaces, busy, failed } = useWorkspaces()
  const workspace = workspaces?.find((w) => String(w.id) === id)
  if (workspace) return <WorkspaceScreen key={workspace.id} workspace={workspace} />
  if (failed) return <Screen />
  if (!workspaces || busy) return <Screen><LoadingTiles /></Screen>
  return <Redirect href="/" /> // deleted, or never there
}
