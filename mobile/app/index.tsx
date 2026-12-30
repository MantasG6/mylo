import { Redirect } from 'expo-router'
import { StyleSheet, View } from 'react-native'
import { api, type Workspace } from '../src/api'
import { LoadingTiles, Screen } from '../src/Screen'
import { NameForm } from '../src/sheets'
import { Heading, T } from '../src/ui'
import { useWorkspaces } from '../src/workspaces'

/** Goes to the first Workspace, or asks for one on the first visit. */
export default function Home() {
  const { workspaces, stale, failed, refresh } = useWorkspaces()
  if (failed) return <Screen />
  if (!workspaces || stale) return <Screen><LoadingTiles /></Screen>
  if (workspaces.length) return <Redirect href={`/w/${workspaces[0].id}`} />
  return (
    <Screen>
      <View style={styles.empty}>
        <Heading level={1} style={styles.centre}>Create your first Workspace</Heading>
        <T muted style={styles.centre}>A Workspace is a board of the Goals you want to keep an eye on.</T>
        <NameForm label="Create Workspace" onSave={async (name) => {
          await api<Workspace>('POST', '/workspaces', { name })
          await refresh()
        }} />
      </View>
    </Screen>
  )
}

const styles = StyleSheet.create({
  empty: { width: '100%', maxWidth: 360, alignSelf: 'center', marginVertical: 32, gap: 16 },
  centre: { textAlign: 'center' },
})
