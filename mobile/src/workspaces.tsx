// The Workspaces, shared by the layout (sidebar, switcher) and the screens.
import { createContext, useContext } from 'react'
import type { Workspace } from './api'

export type WorkspacesState = {
  /** null until loaded. */
  workspaces: Workspace[] | null
  /** After a failed refresh, until a Retry succeeds: do not show tiles from `workspaces`. */
  stale: boolean
  busy: boolean
  failed: boolean
  /** Re-fetches the Workspaces. Never throws: a failure shows the banner, whose Retry repeats only this GET. */
  refresh: () => Promise<void>
  retry: () => void
  openSwitcher: () => void
}

export const WorkspacesContext = createContext<WorkspacesState | null>(null)

export function useWorkspaces() {
  const state = useContext(WorkspacesContext)
  if (!state) throw new Error('useWorkspaces needs the root layout')
  return state
}
