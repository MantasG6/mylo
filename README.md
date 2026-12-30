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

## Mobile app (Expo)
[`mobile/`](mobile) holds the Expo (React Native) app for Android, iOS and the web. It has the same screens as `frontend/`
and will replace it (see [ADR 0002](docs/adr/0002-expo-replaces-the-web-frontend.md)). Until then the jar keeps serving `frontend/`.

Run the backend on `:8080` and allow the Expo web page to call it, then start the app:

```bash
MYLO_CORS_ALLOWED_ORIGINS=http://localhost:8081,http://localhost:5173 ./mvnw spring-boot:run

cd mobile
npm ci
npm start           # press w for the web, or scan the code with a phone
npm run build       # type check + web export into mobile/dist
```

| Setting | Where | What it does |
|---|---|---|
| `MYLO_CORS_ALLOWED_ORIGINS` | backend | Comma-separated web addresses that may call the API from another origin. Empty by default, and `*` is refused. Native apps don't need it. When set, list every address browsers use, including `http://localhost:5173` for the `frontend/` dev server and the public address behind a proxy. |
| `EXPO_PUBLIC_API_URL` | `mobile/` | Address of the API. Optional in development and when the web app is served from the API's own address. Required for store or test builds, with `https`. |

To make installable builds with EAS, once:

1. Create an account at [expo.dev](https://expo.dev), then run `npx eas-cli login` and `npx eas-cli init` in `mobile/`.
2. Host the API on `https` and set `EXPO_PUBLIC_API_URL` for the `preview` and `production` environments in EAS.
3. Run `npx eas-cli build --profile preview`. Android gives an installable APK and iOS a simulator build. Builds for real iPhones need a paid Apple Developer account.

## Agent team
A team of Claude Code agents works through the issues in cloud sessions and opens pull requests. See [docs/agent-team.md](docs/agent-team.md).
