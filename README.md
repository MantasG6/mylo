# Mylo - a place of accountability
Mylo helps you to achieve anything you want by creating a customizable accountability environment to track your goals.
## Core features in MVP
- Create and track goals
- Track streaks
- Pomodoro timer

## API documentation
The API contract is generated from the code (see [ADR 0001](docs/adr/0001-code-first-openapi.md)):
endpoint and field descriptions come from the controllers' and DTOs' Javadoc.

- Swagger UI: `http://localhost:8080/docs` while the app is running
- Committed snapshot: [`docs/openapi.yaml`](docs/openapi.yaml), checked by `OpenApiSnapshotTest`

After changing the API, regenerate the snapshot and review its diff:

```bash
./mvnw test -Dtest=OpenApiSnapshotTest -Dopenapi.update=true
```

Domain terms used across the code and docs are defined in [CONTEXT.md](CONTEXT.md).

## Frontend
A mobile-first web UI (Vite + React + TypeScript, plain CSS) lives in [`frontend/`](frontend); the design is in [docs/ui-spec.md](docs/ui-spec.md).
Screenshots are in [docs/screenshots](docs/screenshots).

`./mvnw package` builds the UI into the jar (Node is downloaded by the frontend-maven-plugin), so
`java -jar target/mylo-0.0.1-SNAPSHOT.jar` serves it at `http://localhost:8080`.
`./mvnw test` does not build it. Add `-Dskip.npm -Dskip.installnodenpm` to `package` to skip the UI build.

To work on the UI, run the backend on `:8080`, then start the dev server (it proxies `/api` to the backend):

```bash
cd frontend
npm install
npm run dev     # http://localhost:5173
npm run build   # type check + build into target/classes/static
```

## Sign-in
People sign in with [Auth0](https://auth0.com). The API only accepts Auth0 access tokens, and every
Workspace, Widget, Goal and Progress belongs to the User who created it: other Users' data is never listed
and responds 404. The first User to sign in gets all data created before sign-in existed.

To set up an Auth0 tenant:

1. **APIs > Create API**: any name, an identifier such as `https://api.mylo.app` (this is the audience),
   signing algorithm RS256. In its settings, turn on **Allow Offline Access** so the app can stay signed in.
2. **Applications > Create Application > Single Page Web Applications**. In its settings:
   - Allowed Callback URLs, Allowed Logout URLs and Allowed Web Origins:
     `http://localhost:5173, http://localhost:8080` plus your production URL.
   - Turn on **Refresh Token Rotation**.
3. Give the backend the tenant's settings, either as `AUTH0_DOMAIN`, `AUTH0_CLIENT_ID` and `AUTH0_AUDIENCE`
   environment variables or in `src/main/resources/secrets.yaml` (git-ignored):

   ```yaml
   mylo:
     auth:
       domain: your-tenant.eu.auth0.com
       client-id: the SPA's Client ID
       audience: https://api.mylo.app
   ```

The UI reads these from `GET /api/auth/config`, so the same build works with any tenant.
In Swagger UI, use **Authorize** with an access token to try the API.
