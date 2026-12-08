import { useEffect, useState } from 'react'
import { api, type Workspace } from './api'
import { GoalsScreen } from './GoalsScreen'
import { NameForm, NameSheet } from './sheets'
import { Banner, Sheet, useAction } from './ui'
import { WorkspaceScreen } from './WorkspaceScreen'

// Hash routes: #/ (first Workspace), #/w/:id, #/goals
function useHash() {
  const [hash, setHash] = useState(location.hash)
  useEffect(() => {
    const update = () => setHash(location.hash)
    addEventListener('hashchange', update)
    return () => removeEventListener('hashchange', update)
  }, [])
  return hash
}

const GridIcon = () => (
  <svg viewBox="0 0 24 24" aria-hidden><path d="M4 4h7v7H4zM13 4h7v7h-7zM4 13h7v7H4zM13 13h7v7h-7z" /></svg>
)
const TargetIcon = () => (
  <svg viewBox="0 0 24 24" aria-hidden><circle cx="12" cy="12" r="8" /><circle cx="12" cy="12" r="3" /></svg>
)

export function App() {
  const hash = useHash()
  const [workspaces, setWorkspaces] = useState<Workspace[] | null>(null)
  const [sheet, setSheet] = useState<'switch' | 'new' | null>(null)
  const load = useAction()
  const firstForm = useAction()

  const fetchWorkspaces = async () => setWorkspaces((await api<Workspace[]>('GET', '/workspaces')).sort((a, b) => a.id - b.id))
  useEffect(() => { load.run(fetchWorkspaces) }, [])

  const onGoals = hash === '#/goals'
  const routeId = Number(hash.match(/^#\/w\/(\d+)$/)?.[1])
  const current = workspaces?.find((w) => w.id === routeId)
  const [lastId, setLastId] = useState<number>()
  if (current && current.id !== lastId) setLastId(current.id)

  // Anything that isn't Goals or an existing Workspace goes to the first Workspace.
  useEffect(() => {
    if (workspaces?.length && !onGoals && !current) location.replace(`#/w/${workspaces[0].id}`)
  }, [workspaces, onGoals, current])

  async function createWorkspace(name: string) {
    const created = await api<Workspace>('POST', '/workspaces', { name })
    await fetchWorkspaces()
    location.hash = `#/w/${created.id}`
  }

  const workspaceHref = `#/w/${lastId ?? workspaces?.[0]?.id ?? ''}`

  let screen
  if (onGoals) {
    screen = <GoalsScreen onChanged={() => fetchWorkspaces().catch(() => {})} />
  } else if (load.error && !workspaces) {
    screen = <Banner onRetry={load.retry} />
  } else if (!workspaces) {
    screen = <div className="grid">{[1, 2, 3].map((i) => <div key={i} className="tile placeholder" />)}</div>
  } else if (workspaces.length === 0) {
    screen = (
      <div className="empty">
        <h1>Create your first Workspace</h1>
        <NameForm label="Create Workspace" action={firstForm} onSave={createWorkspace} />
      </div>
    )
  } else if (current) {
    screen = <WorkspaceScreen key={current.id} workspace={current} onChanged={fetchWorkspaces}
      onSwitch={() => setSheet('switch')} onDeleted={() => { setWorkspaces(workspaces.filter((w) => w !== current)); location.hash = '#/' }} />
  }

  return (
    <div className="app">
      <nav className="sidebar">
        <h2>Workspaces</h2>
        <ul>
          {workspaces?.map((w) => (
            <li key={w.id}><a href={`#/w/${w.id}`} className={!onGoals && w.id === current?.id ? 'active' : ''}>{w.name}</a></li>
          ))}
        </ul>
        <button className="secondary" onClick={() => setSheet('new')}>+ New Workspace</button>
        <hr />
        <a href="#/goals" className={onGoals ? 'active' : ''}>Goals</a>
      </nav>

      <main>{screen}</main>

      <nav className="bottom-nav">
        <a href={workspaceHref} className={onGoals ? '' : 'active'}><GridIcon />Workspace</a>
        <a href="#/goals" className={onGoals ? 'active' : ''}><TargetIcon />Goals</a>
      </nav>

      {sheet === 'switch' && (
        <Sheet title="Workspaces" onClose={() => setSheet(null)}>
          <ul className="list">
            {workspaces?.map((w) => (
              <li key={w.id}>
                <a className={`row ${w.id === current?.id ? 'active' : ''}`} href={`#/w/${w.id}`} onClick={() => setSheet(null)}>{w.name}</a>
              </li>
            ))}
          </ul>
          <button className="secondary" onClick={() => setSheet('new')}>+ New Workspace</button>
        </Sheet>
      )}
      {sheet === 'new' && <NameSheet title="New Workspace" onClose={() => setSheet(null)} onSave={createWorkspace} />}
    </div>
  )
}
