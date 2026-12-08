# 1. The API contract is generated from code, not written spec-first

Date: 2026-12-08

## Status

Accepted

## Context

Mylo started with a hand-written OpenAPI spec (`src/main/resources/openapi.yaml`) intended for spec-driven development. That approach was abandoned: the spec was never served or used for generation, and it drifted far from the real API (wrong paths, methods, error shape, and features that were never built).

## Decision

The OpenAPI document is generated at runtime by springdoc from the controllers and DTOs. Descriptions come from the existing Javadoc (via therapi-runtime-javadoc); constraints come from Bean Validation annotations. Only what code cannot express — the `info` block, tags, shared error responses, and the polymorphic Widget Content — is added through springdoc customizers.

A generated snapshot is committed at `docs/openapi.yaml` and a test fails when it no longer matches the running application, so contract changes show up in diffs and the spec stays readable without starting the app.

## Consequences

- The spec cannot drift from the implementation; there is no second source of truth to maintain.
- The contract is designed in Java, not YAML. Contract changes are reviewed through the snapshot diff.
- Where the code's shape is awkward (shared create/update DTOs, generic Widget Content), the docs describe it as-is; fixing the shape is a code change, tracked separately.
- The old hand-written spec is deleted; it remains in git history.
