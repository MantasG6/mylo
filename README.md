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

## Frontend (Expo)
One Expo (React Native) app in [`mobile/`](mobile) runs on Android, iOS and the web
(see [ADR 0002](docs/adr/0002-expo-replaces-the-web-frontend.md)). The design is in [docs/ui-spec.md](docs/ui-spec.md),
and screenshots are in [docs/screenshots](docs/screenshots).

`./mvnw package` builds the web app into the jar (Node is downloaded by the frontend-maven-plugin), so
`java -jar target/mylo-0.0.1-SNAPSHOT.jar` serves it at `http://localhost:8080`.
`./mvnw test` does not build it. Add `-Dskip.npm -Dskip.installnodenpm` to `package` to skip the web build.

To work on the app, run the backend on `:8080` and allow the Expo web page to call it, then start the app:

```bash
MYLO_CORS_ALLOWED_ORIGINS=http://localhost:8081 ./mvnw spring-boot:run

cd mobile
npm ci
npm start           # press w for the web, or scan the code with a phone
npm run build       # type check + web export into mobile/dist
```

| Setting | Where | What it does |
|---|---|---|
| `MYLO_CORS_ALLOWED_ORIGINS` | backend | Comma-separated web addresses that may call the API from another origin. Empty by default, and `*` is refused. Native apps don't need it. When set, list every address browsers use, including the public address behind a proxy. |
| `EXPO_PUBLIC_API_URL` | `mobile/` | Address of the API. Optional in development, and ignored by `./mvnw package`, because the jar's web app calls its own address. Required for store or test builds, with `https`. |

To make installable builds with EAS, once:

1. Create an account at [expo.dev](https://expo.dev), then run `npx eas-cli login` and `npx eas-cli init` in `mobile/`.
2. Host the API on `https` and set `EXPO_PUBLIC_API_URL` for the `preview` and `production` environments in EAS.
3. Run `npx eas-cli build --profile preview`. Android gives an installable APK and iOS a simulator build. Builds for real iPhones need a paid Apple Developer account.

## Agent team
A team of Claude Code agents works through the issues in cloud sessions and opens pull requests. See [docs/agent-team.md](docs/agent-team.md).
