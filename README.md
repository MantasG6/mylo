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
