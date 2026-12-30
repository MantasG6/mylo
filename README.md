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

## Agent team
A team of Claude Code agents works through the issues in cloud sessions and opens pull requests. See [docs/agent-team.md](docs/agent-team.md).
