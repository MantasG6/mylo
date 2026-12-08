// Sign-in with Auth0. The settings come from the backend (GET /api/auth/config), so one build works with any tenant.
import { Auth0Provider, useAuth0 } from '@auth0/auth0-react'
import { useEffect, useState, type ReactNode } from 'react'
import { api, setAccessTokenGetter } from './api'

type AuthConfig = { domain: string; clientId: string; audience: string }

export function AuthProvider({ children }: { children: ReactNode }) {
  const [config, setConfig] = useState<AuthConfig | null>(null)
  const [failed, setFailed] = useState(false)
  useEffect(() => {
    api<AuthConfig>('GET', '/auth/config').then(setConfig, () => setFailed(true))
  }, [])

  if (failed) return <Centered><p className="error">Can't reach Mylo. Check your connection and reload.</p></Centered>
  if (!config) return null

  return (
    <Auth0Provider
      domain={config.domain}
      clientId={config.clientId}
      authorizationParams={{ audience: config.audience, redirect_uri: location.origin + location.pathname }}
      // Stay signed in across reloads and app restarts (needs Refresh Token Rotation on the Auth0 application).
      cacheLocation="localstorage"
      useRefreshTokens
      // Back to the screen the user signed in from, without the ?code=&state= Auth0 added.
      onRedirectCallback={(state) => history.replaceState(null, '', location.pathname + (state?.returnTo ?? ''))}
    >
      {children}
    </Auth0Provider>
  )
}

/** Shows the sign-in screen until the user is signed in, then its children. */
export function AuthGate({ children }: { children: ReactNode }) {
  const { isLoading, isAuthenticated, error, loginWithRedirect, getAccessTokenSilently } = useAuth0()
  const [ready, setReady] = useState(false)

  useEffect(() => {
    if (!isAuthenticated) return
    setAccessTokenGetter(async () => (await getAccessTokenSilently()) ?? '')
    setReady(true)
    return () => setAccessTokenGetter(null)
  }, [isAuthenticated, getAccessTokenSilently])

  if (isLoading) return null
  if (isAuthenticated) return ready ? <>{children}</> : null

  const signIn = (signup: boolean) => loginWithRedirect({
    appState: { returnTo: location.hash },
    authorizationParams: signup ? { screen_hint: 'signup' } : undefined,
  })
  return (
    <Centered>
      <h1>Mylo</h1>
      <p className="muted">A place of accountability. Sign in to see your Workspaces and Goals.</p>
      {error && <p className="error">Sign-in failed: {error.message}</p>}
      <button className="primary wide" onClick={() => signIn(false)}>Sign in</button>
      <button className="secondary wide" onClick={() => signIn(true)}>Create account</button>
    </Centered>
  )
}

export function useSignOut() {
  const { logout } = useAuth0()
  return () => logout({ logoutParams: { returnTo: location.origin + location.pathname } })
}

function Centered({ children }: { children: ReactNode }) {
  return <main className="empty signin">{children}</main>
}
